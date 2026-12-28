package com.wtn.marks;
import jakarta.persistence.*;
@Entity
public class Notification {
    @Id public Long studentId;
    public String message;
}
