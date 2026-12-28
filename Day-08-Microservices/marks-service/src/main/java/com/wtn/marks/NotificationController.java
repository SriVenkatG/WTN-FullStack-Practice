package com.wtn.marks;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/marks/notifications")
public class NotificationController {
    private final NotificationRepository repo;
    public NotificationController(NotificationRepository repo){this.repo=repo;}
    @GetMapping public List<Notification> all(){return repo.findAll();}
}
