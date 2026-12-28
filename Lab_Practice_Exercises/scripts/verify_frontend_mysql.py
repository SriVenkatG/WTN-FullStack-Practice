"""Verify both actual frontend applications with a disposable MySQL backend."""
import json
import os
from pathlib import Path
import subprocess
import time
import urllib.request
from playwright.sync_api import sync_playwright, expect

ROOT = Path(__file__).resolve().parents[1]
student = {
    "studentId": 81, "studentName": "MySQL Student", "department": "CSE",
    "email": "mysqlstudent@example.com", "marks": 88,
}
req = urllib.request.Request(
    "http://127.0.0.1:8080/students", data=json.dumps(student).encode(),
    headers={"Content-Type": "application/json"}, method="POST",
)
with urllib.request.urlopen(req, timeout=15) as response:
    assert response.status == 201
    created = json.load(response)
sql = subprocess.check_output(
    ["docker", "exec", "wtn-mysql", "mysql", "-uroot", "-pwtn-lab-local",
     "--table", "-e", "SELECT VERSION(); USE studentdb; SELECT student_id, student_name, department, email, marks FROM student WHERE student_id=81;"],
    text=True, stderr=subprocess.DEVNULL,
)
assert "MySQL Student" in sql, sql

processes = []
try:
    for folder, command, port in [
        ("Day-14-React-Setup/student-react-app", ["npm", "run", "dev", "--", "--host", "127.0.0.1"], 5173),
        ("Day-25-Angular-CLI/student-angular-app", ["npm", "start", "--", "--host", "127.0.0.1"], 4200),
    ]:
        proc = subprocess.Popen(command, cwd=ROOT / folder)
        processes.append(proc)
        for _ in range(90):
            try:
                with urllib.request.urlopen(f"http://127.0.0.1:{port}", timeout=2):
                    break
            except OSError:
                if proc.poll() is not None:
                    raise RuntimeError(f"Server on {port} exited")
                time.sleep(1)
        else:
            raise RuntimeError(f"Server on {port} timed out")
    evidence = {"actual_mysql_query": sql, "created_via_api": created, "frontends": []}
    with sync_playwright() as pw:
        browser = pw.chromium.launch(headless=True)
        page = browser.new_page(viewport={"width": 1200, "height": 850})
        for url, folder in [
            ("http://127.0.0.1:5173/api", "Day-22-React-API-Integration"),
            ("http://127.0.0.1:4200/students", "Day-31-Angular-Routing-REST"),
        ]:
            page.goto(url, wait_until="networkidle")
            expect(page.get_by_role("cell", name="MySQL Student", exact=True)).to_be_visible(timeout=20000)
            expect(page.get_by_role("cell", name="mysqlstudent@example.com", exact=True)).to_be_visible()
            page.screenshot(path=str(ROOT / folder / "screenshots/mysql-frontend.jpg"), full_page=True, type="jpeg", quality=70)
            evidence["frontends"].append({"url": url, "verified_visible_student": student["studentName"]})
        browser.close()
    (ROOT / "Day-31-Angular-Routing-REST/screenshots/mysql-frontend.json").write_text(json.dumps(evidence, indent=2) + "\n")
    print("Verified MySQL student record through Spring Boot API and both running frontend dashboards.")
finally:
    for proc in reversed(processes):
        proc.terminate()
        try:
            proc.wait(timeout=12)
        except subprocess.TimeoutExpired:
            proc.kill()
