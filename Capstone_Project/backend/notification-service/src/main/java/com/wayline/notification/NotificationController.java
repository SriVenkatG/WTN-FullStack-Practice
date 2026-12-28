package com.wayline.notification;
import com.wayline.shared.*;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("hasRole('PASSENGER')")
public class NotificationController {
    private final NotificationRepository repository;
    NotificationController(NotificationRepository repository){this.repository=repository;}
    @GetMapping("/me")
    public List<Notification> list(@AuthenticationPrincipal JwtService.User user){return repository.findByPassengerIdOrderByCreatedAtDesc(user.id());}
    @PutMapping("/{id}/read") @Transactional
    public Notification read(@PathVariable String id,@AuthenticationPrincipal JwtService.User user){
        Notification n=repository.findById(id).orElseThrow(()->ApiError.missing("Notification not found."));
        if(!n.passengerId.equals(user.id()))throw ApiError.forbidden("This notification belongs to another passenger.");
        n.readFlag=true;return n;
    }
}
