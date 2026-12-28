"""Run the reservation case study through the API Gateway against real services."""
from seed import call, login_admin, populate, BASE
import json
import os
import time
import urllib.request
from pathlib import Path
from concurrent.futures import ThreadPoolExecutor

ROOT = Path(__file__).resolve().parents[1]
results = []
def check(name, condition, details=None):
    assert condition, (name, details)
    results.append({"check": name, "result": "PASS", "details": details})
    print("PASS:", name, flush=True)

def eventually(fn, predicate, attempts=30):
    for _ in range(attempts):
        try:
            value=fn()
            if predicate(value): return value
        except Exception as exc:
            print("Waiting:",str(exc)[:120],flush=True)
        time.sleep(2)
    raise AssertionError("Expected state not reached")

admin=login_admin()
date=populate(admin)
schedules=call("/routes/search?origin=Vijayawada&destination=Hyderabad&date="+date)
check("Route search returns future buses",len(schedules)>=3,{"date":date,"schedules":len(schedules)})
schedule=schedules[0]
def register(name,email):
    return eventually(lambda:call("/auth/register","POST",{"name":name,"email":email,"phone":"9876501234","password":os.environ["PASSENGER_TEST_PASSWORD"]},expect=(201,409)),lambda x:"token" in x)
p=register("Anu Sharma","anu.api@example.com");other=register("Ravi Kumar","ravi.api@example.com")
token=p["token"];other_token=other["token"]
check("Passenger registration issues passenger JWT",p["role"]=="PASSENGER")
login=call("/auth/login","POST",{"email":p["email"],"password":os.environ["PASSENGER_TEST_PASSWORD"]})
check("Login",login["id"]==p["id"])
check("Invalid credentials rejected","message" in call("/auth/login","POST",{"email":p["email"],"password":"wrong"},expect=(401,)))
check("Duplicate registration rejected","message" in call("/auth/register","POST",{"name":"Anu","email":p["email"],"phone":"9876501234","password":os.environ["PASSENGER_TEST_PASSWORD"]},expect=(409,)))
check("Unauthorized access rejected","message" in call("/bookings/me",expect=(401,)))
check("Passenger cannot create operators","message" in call("/buses/operators","POST",{"name":"Unauthorized","email":"x@example.com","phone":"9876500000"},token,expect=(403,)))
profile=call("/passengers/me",token=token)
check("Passenger profile created by AuthService",profile["email"]==p["email"])
profile=call("/passengers/me","PUT",{"name":"Anu Sharma","phone":"9876509999"},token)
check("Passenger profile update",profile["phone"]=="9876509999")
map_=call("/bookings/seats?scheduleId="+str(schedule["id"]))
check("Seat map returns real capacity",map_["capacity"]==schedule["capacity"])
hold=call("/bookings/holds","POST",{"scheduleId":schedule["id"],"seats":[1,2],"passengerName":"Anu Sharma"},token)
ref=hold["reference"]
check("Reservation held and server calculates fare",hold["status"]=="HELD" and hold["total"]==2*schedule["fare"],{"booking":ref,"total":hold["total"],"seats":hold["seats"]})
check("Double-booking prevented","message" in call("/bookings/holds","POST",{"scheduleId":schedule["id"],"seats":[2],"passengerName":"Ravi Kumar"},other_token,expect=(409,)))
check("Booking ownership enforced","message" in call("/bookings/"+ref,token=other_token,expect=(403,)))
check("Invalid seats rejected","message" in call("/bookings/holds","POST",{"scheduleId":schedule["id"],"seats":[999],"passengerName":"Ravi Kumar"},other_token,expect=(400,)))
check("Declined test payment does not confirm","message" in call("/bookings/"+ref+"/pay","POST",{"method":"UPI","approve":False},token,expect=(400,)))
check("Hold remains active after declined payment",call("/bookings/"+ref,token=token)["status"]=="HELD")
paid=call("/bookings/"+ref+"/pay","POST",{"method":"UPI","approve":True},token)
check("Successful reservation and test payment",paid["status"]=="CONFIRMED" and paid["transactionReference"].startswith("TEST-PAY-"),{"reference":ref,"transaction":paid["transactionReference"]})
retry=call("/bookings/"+ref+"/pay","POST",{"method":"UPI","approve":True},token)
check("Payment retry is idempotent",retry["transactionReference"]==paid["transactionReference"])
payment=call("/payments/"+ref,token=token)
check("Payment persisted in independent service",payment["status"]=="SUCCESS" and payment["amount"]==hold["total"])
req=urllib.request.Request(BASE+"/bookings/"+ref+"/ticket",headers={"Authorization":"Bearer "+token})
with urllib.request.urlopen(req,timeout=15) as response:
    pdf=response.read();check("E-ticket downloadable PDF",response.headers.get_content_type()=="application/pdf" and pdf.startswith(b"%PDF-1.4") and ref.encode() in pdf,{"bytes":len(pdf)})
(ROOT/"screenshots"/"api-e-ticket.pdf").write_bytes(pdf)
notices=eventually(lambda:call("/notifications/me",token=token),lambda rows:any(n["bookingReference"]==ref and n["type"]=="BOOKING_CONFIRMED" for n in rows))
check("Kafka confirmation consumed and stored",any(n["bookingReference"]==ref for n in notices))
check("Booking history contains confirmed reservation",any(t["reference"]==ref and t["status"]=="CONFIRMED" for t in call("/bookings/me",token=token)))
cancelled=call("/bookings/"+ref+"/cancel","POST",token=token)
check("Cancellation produces test refund",cancelled["status"]=="CANCELLED" and cancelled["refundReference"].startswith("TEST-REF-"),{"refund":cancelled["refundReference"]})
check("Refund persisted",call("/payments/"+ref,token=token)["status"]=="REFUNDED")
cancel_retry=call("/bookings/"+ref+"/cancel","POST",token=token)
check("Cancellation is idempotent",cancel_retry["refundReference"]==cancelled["refundReference"])
check("Cancelled seats released",not set([1,2]).intersection(call("/bookings/seats?scheduleId="+str(schedule["id"]))["occupied"]))
notices=eventually(lambda:call("/notifications/me",token=token),lambda rows:any(n["bookingReference"]==ref and n["type"]=="BOOKING_CANCELLED" for n in rows))
check("Kafka cancellation notification consumed",any(n["type"]=="BOOKING_CANCELLED" for n in notices))
notice=next(n for n in notices if n["type"]=="BOOKING_CANCELLED")
check("Notification mark as read",call("/notifications/"+notice["eventId"]+"/read","PUT",token=token)["readFlag"])
# Admin verifies real CRUD using independent records.
operator=call("/buses/operators","POST",{"name":"Verification Coaches","email":"ops@example.com","phone":"9000000099"},admin)
operator=call("/buses/operators/"+str(operator["id"]),"PUT",{"name":"Verification Coaches Updated","email":"ops@example.com","phone":"9000000099"},admin)
check("Admin operator create/update",operator["name"].endswith("Updated"))
bus=call("/buses","POST",{"registration":"AP16TEST01","operatorId":operator["id"],"type":"AC_SEATER","capacity":30},admin)
bus=call("/buses/"+str(bus["id"]),"PUT",{"registration":"AP16TEST01","operatorId":operator["id"],"type":"AC_SEATER","capacity":32},admin)
check("Admin bus create/update",bus["capacity"]==32)
route=call("/routes","POST",{"origin":"Guntur","destination":"Nellore","distanceKm":220},admin)
route=call("/routes/"+str(route["id"]),"PUT",{"origin":"Guntur","destination":"Nellore","distanceKm":225},admin)
check("Admin route create/update",route["distanceKm"]==225)
new_schedule=call("/routes/schedules","POST",{"routeId":route["id"],"busId":bus["id"],"departure":date+"T08:00:00","arrival":date+"T12:00:00","fare":550,"boardingPoint":"Guntur Central","droppingPoint":"Nellore Terminal"},admin)
new_schedule=call("/routes/schedules/"+str(new_schedule["id"]),"PUT",{"routeId":route["id"],"busId":bus["id"],"departure":date+"T08:00:00","arrival":date+"T12:00:00","fare":575,"boardingPoint":"Guntur Central","droppingPoint":"Nellore Terminal"},admin)
check("Admin schedule create/update",new_schedule["fare"]==575)
check("Bus deactivation blocked while future schedule exists","message" in call("/buses/"+str(bus["id"]),"DELETE",token=admin,expect=(409,)))
call("/routes/schedules/"+str(new_schedule["id"]),"DELETE",token=admin)
call("/routes/"+str(route["id"]),"DELETE",token=admin)
call("/buses/"+str(bus["id"]),"DELETE",token=admin)
call("/buses/operators/"+str(operator["id"]),"DELETE",token=admin)
check("Admin deactivation retains inactive records",any(x["id"]==bus["id"] and not x["active"] for x in call("/buses",token=admin)))
check("Admin can review bookings and payments",any(x["reference"]==ref for x in call("/bookings",token=admin)) and any(x["bookingReference"]==ref for x in call("/payments",token=admin)))
# True concurrent hold attempts from different authenticated users for the same seat.
def compete(person):
    return call("/bookings/holds","POST",{"scheduleId":schedule["id"],"seats":[9],"passengerName":"Race check"},person,expect=(201,409))
with ThreadPoolExecutor(max_workers=2) as executor:
    attempts=list(executor.map(compete,[token,other_token]))
winners=[x for x in attempts if x.get("status")=="HELD"]
check("Concurrent seat claims have exactly one winner",len(winners)==1,{"successful_claims":len(winners)})
winner=winners[0]
owner_token=token if attempts[0].get("reference")==winner["reference"] else other_token
call("/bookings/"+winner["reference"]+"/cancel","POST",token=owner_token)
# Retain a confirmed real reservation to demonstrate occupied seats and nonzero admin figures.
retained=call("/bookings/holds","POST",{"scheduleId":schedule["id"],"seats":[11,12],"passengerName":"Anu Sharma"},token)
retained=call("/bookings/"+retained["reference"]+"/pay","POST",{"method":"CARD","approve":True},token)
check("Confirmed reservation remains in seat inventory",retained["status"]=="CONFIRMED" and {11,12}.issubset(call("/bookings/seats?scheduleId="+str(schedule["id"]))["occupied"]))
(ROOT/"screenshots"/"api-verification.json").write_text(json.dumps({"passed":len(results),"checks":results},indent=2)+"\n")
(ROOT/"screenshots"/"travel-date.txt").write_text(date+"\n")
print(f"All {len(results)} API verification checks passed.",flush=True)
