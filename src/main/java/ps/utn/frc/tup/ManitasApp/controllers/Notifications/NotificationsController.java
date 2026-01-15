package ps.utn.frc.tup.ManitasApp.controllers.Notifications;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.models.notifications.Notification;
import ps.utn.frc.tup.ManitasApp.services.notifications.NotificationsService;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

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

    @GetMapping("/unread-count")
    public ResponseEntity<UnreadCountResponse> getUnreadCount(@RequestParam String username) {
        long count = notificationsService.countUnread(username);
        return ResponseEntity.ok(new UnreadCountResponse(count));
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam String username) {
        return notificationsService.subscribe(username);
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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id, @RequestParam String username) {
        notificationsService.deleteNotification(username, id);
        return ResponseEntity.ok().build();
    }

    public record UnreadCountResponse(long count) {}
}
