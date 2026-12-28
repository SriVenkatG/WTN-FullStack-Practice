USE studentdb;
SELECT * FROM student;
SELECT * FROM student WHERE department = 'CSE';
SELECT * FROM student WHERE marks > 75 ORDER BY marks DESC;
SELECT department, COUNT(*) AS total FROM student GROUP BY department;
SELECT * FROM student ORDER BY student_name LIMIT 5 OFFSET 0;
