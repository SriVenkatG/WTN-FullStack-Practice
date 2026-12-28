package com.wtn.students;
public class DuplicateStudentException extends RuntimeException {
    public DuplicateStudentException(String message) { super(message); }
    public DuplicateStudentException() { super("Student already exists"); }
}
