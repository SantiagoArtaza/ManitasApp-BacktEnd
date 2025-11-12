package ps.utn.frc.tup.ManitasApp.controllers.Notifications;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.models.notifications.Notification;
import ps.utn.frc.tup.ManitasApp.services.notifications.NotificationsService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationsController {

    private final NotificationsService notificationsService;

    @GetMapping
    public ResponseEntity<List<Notification>> getMyNotifications(@RequestParam String username) {
        return ResponseEntity.ok(notificationsService.getForUser(username));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id, @RequestParam String username) {
        notificationsService.markAsRead(username, id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(@RequestParam String username) {
        notificationsService.markAllAsRead(username);
        return ResponseEntity.ok().build();
    }
}

