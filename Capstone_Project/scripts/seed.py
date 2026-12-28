"""Populate a clean Wayline installation with fictional operators and future schedules."""
import datetime as dt
import json
import os
import time
import urllib.error
import urllib.request
from pathlib import Path
from zoneinfo import ZoneInfo

BASE = os.environ.get("WAYLINE_API", "http://localhost:8080/api")
ROOT = Path(__file__).resolve().parents[1]
def config(name, default=None):
    if name in os.environ:
        return os.environ[name]
    env = ROOT / ".env"
    if env.exists():
        for line in env.read_text().splitlines():
            if line.startswith(name + "="):
                return line.split("=", 1)[1]
    return default

def call(path, method="GET", body=None, token=None, expect=(200, 201, 204)):
    headers = {"Accept": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    if body is not None:
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(BASE + path, headers=headers, method=method, data=json.dumps(body).encode() if body is not None else None)
    try:
        with urllib.request.urlopen(req, timeout=30) as r:
            raw = r.read()
            assert r.status in expect, (r.status, path)
            return json.loads(raw) if raw else None
    except urllib.error.HTTPError as e:
        if e.code in expect:
            return json.loads(e.read() or b"{}")
        raise RuntimeError(f"{method} {path}: {e.code} {e.read().decode(errors='replace')}") from e

def login_admin():
    password = config("ADMIN_PASSWORD")
    if not password:
        raise RuntimeError("Set ADMIN_PASSWORD in .env or your environment.")
    for i in range(75):
        try:
            session = call("/auth/login", "POST", {"email": config("ADMIN_EMAIL", "admin@wayline.local"), "password": password})
            token = session["token"]
            # Confirm that discovery has registered the bus, route, and booking services.
            for path in ["/buses/operators", "/routes", "/bookings"]:
                call(path, token=token)
            # Gateway readiness does not guarantee that every downstream client has fetched its registry.
            time.sleep(10)
            return token
        except Exception as e:
            if i == 74:
                raise
            print("Waiting for gateway/discovery:", str(e)[:150], flush=True)
            time.sleep(4)

def populate(token):
    def ready_call(path, method="GET", body=None):
        for attempt in range(12):
            try:
                return call(path, method, body, token)
            except RuntimeError as error:
                # A discovery 503 happens before the service processes this seed request.
                # Let Eureka clients refresh rather than failing a clean start.
                if ": 503 " not in str(error) or attempt == 11:
                    raise
                print("Discovery warming up:", str(error)[:160], flush=True)
                time.sleep(5)
    def get(path): return ready_call(path)
    def post(path, body): return ready_call(path, "POST", body)
    operators = get("/buses/operators")
    operator_specs = [("Riverline Coaches", "dispatch@riverline.example", "9000000001"), ("Deccan Horizon", "dispatch@deccanhorizon.example", "9000000002"), ("Coastway Transit", "dispatch@coastway.example", "9000000003")]
    ops={}
    for name,email,phone in operator_specs:
        row=next((x for x in operators if x["name"]==name),None) or post("/buses/operators",{"name":name,"email":email,"phone":phone})
        ops[name]=row["id"]
    buses=get("/buses")
    specs=[("AP16WL0101","Riverline Coaches","AC_SEATER",40),("AP16WL0102","Deccan Horizon","AC_SLEEPER",32),("AP16WL0103","Coastway Transit","NON_AC_SEATER",44)]
    bus_ids=[]
    for registration,operator,type_,capacity in specs:
        row=next((b for b in buses if b["registration"]==registration),None) or post("/buses",{"registration":registration,"operatorId":ops[operator],"type":type_,"capacity":capacity})
        bus_ids.append(row["id"])
    routes=get("/routes")
    route_ids={}
    for origin,destination,distance in [("Vijayawada","Hyderabad",280),("Hyderabad","Vijayawada",280),("Vijayawada","Visakhapatnam",350)]:
        route=next((r for r in routes if r["origin"]==origin and r["destination"]==destination),None) or post("/routes",{"origin":origin,"destination":destination,"distanceKm":distance})
        route_ids[(origin,destination)]=route["id"]
    existing=get("/routes/schedules")
    start=dt.datetime.now(ZoneInfo("Asia/Kolkata")).date()+dt.timedelta(days=1)
    for n in range(3):
        date=start+dt.timedelta(days=n)
        rows=[(bus_ids[0],("Vijayawada","Hyderabad"),7,0,5,650,"Pandit Nehru Bus Station","MGBS Terminal"),
              (bus_ids[1],("Vijayawada","Hyderabad"),21,30,6,990,"Benz Circle","LB Nagar"),
              (bus_ids[2],("Vijayawada","Hyderabad"),14,0,6,520,"Pandit Nehru Bus Station","MGBS Terminal")]
        for bus,route,hour,minute,hours,fare,boarding,dropping in rows:
            departure=dt.datetime.combine(date,dt.time(hour,minute));arrival=departure+dt.timedelta(hours=hours)
            if not any(r["busId"]==bus and r["departure"][:16]==departure.isoformat()[:16] for r in existing):
                row=post("/routes/schedules",{"routeId":route_ids[route],"busId":bus,"departure":departure.isoformat(),"arrival":arrival.isoformat(),"fare":fare,"boardingPoint":boarding,"droppingPoint":dropping})
                existing.append(row)
    # Additional searches on the next day using non-overlapping times.
    for bus,route,hour,hours,fare,boarding,dropping in [
        (bus_ids[0],("Hyderabad","Vijayawada"),15,5,680,"MGBS Terminal","Pandit Nehru Bus Station"),
        (bus_ids[2],("Vijayawada","Visakhapatnam"),5,7,720,"Pandit Nehru Bus Station","Dwaraka Bus Station")]:
        departure=dt.datetime.combine(start,dt.time(hour));arrival=departure+dt.timedelta(hours=hours)
        if not any(r["busId"]==bus and r["departure"][:16]==departure.isoformat()[:16] for r in existing):
            post("/routes/schedules",{"routeId":route_ids[route],"busId":bus,"departure":departure.isoformat(),"arrival":arrival.isoformat(),"fare":fare,"boardingPoint":boarding,"droppingPoint":dropping})
    print("Fictional operators, buses, routes and future schedules created. Travel date:",start)
    return start.isoformat()
if __name__=="__main__":
    populate(login_admin())
