package ps.utn.frc.tup.ManitasApp.services.notifications;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ps.utn.frc.tup.ManitasApp.models.notifications.Notification;
import ps.utn.frc.tup.ManitasApp.repositories.notifications.NotificationRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationsService {

    private final NotificationRepository notificationRepository;

    @Transactional(readOnly = true)
    public List<Notification> getForUser(String username) {
        return notificationRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    @Transactional
    public void markAsRead(String username, Long id) {
        notificationRepository.findByIdAndUsername(id, username).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }

    @Transactional
    public void markAllAsRead(String username) {
        var list = notificationRepository.findByUsernameOrderByCreatedAtDesc(username);
        for (var n : list) {
            if (!n.isRead()) {
                n.setRead(true);
            }
        }
        notificationRepository.saveAll(list);
    }

    @Transactional
    public Notification create(Notification notification) {
        if (notification.getUsername() == null || notification.getUsername().isBlank()) {
            throw new IllegalArgumentException("username es requerido para la notificación");
        }
        if (notification.getType() == null) {
            notification.setType("general");
        }
        return notificationRepository.save(notification);
    }

    @Transactional
    public Notification create(String username, String type, String title, String message, String roleTarget, String extra) {
        Notification n = Notification.builder()
                .username(username)
                .type(type)
                .title(title)
                .message(message)
                .read(false)
                .roleTarget(roleTarget)
                .extra(extra)
                .build();
        return notificationRepository.save(n);
    }
}
