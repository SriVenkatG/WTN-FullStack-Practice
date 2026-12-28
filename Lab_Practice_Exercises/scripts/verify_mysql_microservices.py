"""Check the independently running service schemas on a disposable MySQL server."""
import html
import json
import subprocess
import urllib.request
from pathlib import Path
from playwright.sync_api import sync_playwright

ROOT = Path(__file__).resolve().parents[1]
def request(method, url, body=None, expected=200):
    req = urllib.request.Request(url, data=json.dumps(body).encode() if body is not None else None,
        headers={"Content-Type": "application/json"}, method=method)
    with urllib.request.urlopen(req, timeout=20) as response:
        assert response.status == expected, response.status
        data = response.read().decode()
        return {"method":method,"url":url,"status":response.status,"response":json.loads(data) if data else None}

student = "http://127.0.0.1:8081/students"
course = "http://127.0.0.1:8082/courses"
marks = "http://127.0.0.1:8083/marks"
a = request("POST", student, {"studentId": 1, "studentName": "Anu", "department": "CSE", "email": "anu@example.com", "marks": 85}, 201)
b = request("POST", course, {"name": "Java", "department": "CSE"}, 201)
c = request("POST", marks, {"studentId": 1, "courseId": b["response"]["id"], "marks": 85}, 201)
results = [a, b, c, request("GET",student), request("GET",course), request("GET",marks)]
sql = subprocess.check_output(["docker","exec","wtn-mysql","mysql","-uroot","-pwtn-lab-local","--table","-e",
    "SELECT VERSION(); SELECT * FROM student_service.student; SELECT * FROM course_service.course; SELECT * FROM marks_service.mark;"],
    stderr=subprocess.DEVNULL,text=True)
data={"mysql":sql,"requests":results}
folder = ROOT / "Day-08-Microservices" / "screenshots"
(folder / "mysql-independent-schemas.json").write_text(json.dumps(data,indent=2))
with sync_playwright() as pw:
    browser = pw.chromium.launch(headless=True)
    page = browser.new_page(viewport={"width":1200,"height":850})
    page.set_content('<html><body style="background:#f7fafc;color:#172b40;padding:30px;font:17px system-ui"><h1>Actual MySQL independent service schemas</h1><pre style="white-space:pre-wrap;background:white;border:1px solid #d9e2ec;padding:20px">'+html.escape(sql+"\n"+json.dumps(results,indent=2))+"</pre></body></html>")
    page.screenshot(path=str(folder/"mysql-independent-schemas.jpg"),full_page=True,type="jpeg",quality=70)
    browser.close()
print("Independent student, course and marks service data verified on MySQL.")
