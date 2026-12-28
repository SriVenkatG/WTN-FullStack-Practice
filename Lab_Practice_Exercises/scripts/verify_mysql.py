"""Run on a disposable lab MySQL server, with the application already running."""
import html
import json
import subprocess
import urllib.request
from pathlib import Path
from playwright.sync_api import sync_playwright

ROOT = Path(__file__).resolve().parents[1]
BASE = "http://127.0.0.1:8080"
def call(method, path, body=None, expected=200):
    req = urllib.request.Request(BASE + path, data=json.dumps(body).encode() if body is not None else None,
        headers={"Content-Type": "application/json"}, method=method)
    with urllib.request.urlopen(req, timeout=15) as response:
        data = response.read().decode()
        assert response.status == expected, response.status
        return {"method": method, "path": path, "status": response.status, "response": json.loads(data) if data else None}

student = {"studentId": 1, "studentName": "Anu", "department": "CSE", "email": "anu@example.com", "marks": 85}
requests = [
    call("POST", "/students", student, 201),
    call("POST", "/students", dict(student, studentId=2, studentName="Ravi", department="ECE", email="ravi@example.com", marks=72), 201),
    call("GET", "/students/department/CSE"),
    call("GET", "/students/name/Anu"),
    call("GET", "/students/above/75"),
]
sql = "SELECT VERSION(); USE studentdb; SHOW TABLES; SELECT student_id, student_name, department, email, marks FROM student;"
def sql_query(query):
    return subprocess.check_output(["docker", "exec", "wtn-mysql", "mysql", "-uroot", "-pwtn-lab-local", "--table", "-e", query],
        text=True, stderr=subprocess.DEVNULL)

reports = [
    ("Day-02-Spring-Data-JPA", "mysql-verified", "Actual MySQL database and Spring Boot JPA output", {"mysql": sql_query(sql), "requests": requests}),
    ("Day-13-GenAI-Backend-Evaluation", "mysql-verified-queries", "Actual MySQL query output", {"mysql": sql_query((ROOT / "database/queries.sql").read_text())}),
]
with sync_playwright() as pw:
    browser = pw.chromium.launch(headless=True)
    page = browser.new_page(viewport={"width":1200,"height":850})
    for day, name, title, data in reports:
        folder = ROOT / day / "screenshots"
        folder.mkdir(exist_ok=True)
        (folder / (name + ".json")).write_text(json.dumps(data, indent=2))
        content = html.escape(data["mysql"] + "\n" + json.dumps(data.get("requests", []), indent=2))
        page.set_content(f'<html><body style="background:#f7fafc;color:#172b40;padding:30px;font:17px system-ui"><h1>{title}</h1><pre style="white-space:pre-wrap;background:white;border:1px solid #d9e2ec;padding:20px">{content}</pre></body></html>')
        page.screenshot(path=str(folder / (name + ".jpg")), full_page=True, type="jpeg", quality=70)
    browser.close()
print("MySQL version, student records and reviewed SQL successfully verified.")
