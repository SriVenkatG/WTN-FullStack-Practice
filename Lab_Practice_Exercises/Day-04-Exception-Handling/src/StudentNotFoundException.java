package com.wtn.students;
public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(String message) { super(message); }
    public StudentNotFoundException() { super("Student not found"); }
}
