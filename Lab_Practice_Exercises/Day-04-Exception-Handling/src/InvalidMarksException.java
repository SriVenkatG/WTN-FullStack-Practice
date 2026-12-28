package com.wtn.students;
public class InvalidMarksException extends RuntimeException {
    public InvalidMarksException(String message) { super(message); }
    public InvalidMarksException() { super("Marks must be between 0 and 100"); }
}
