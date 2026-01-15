package ps.utn.frc.tup.ManitasApp.services.notifications;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ps.utn.frc.tup.ManitasApp.models.notifications.Notification;
import ps.utn.frc.tup.ManitasApp.repositories.notifications.NotificationRepository;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class NotificationsService {

    private final NotificationRepository notificationRepository;

    private final Map<String, List<SseEmitter>> emittersByUser = new ConcurrentHashMap<>();

    @Transactional(readOnly = true)
    public List<Notification> getForUser(String username) {
        return notificationRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    @Transactional(readOnly = true)
    public long countUnread(String username) {
        return notificationRepository.countByUsernameAndReadIsFalse(username);
    }

    /** Suscribe un cliente a eventos SSE para su usuario */
    public SseEmitter subscribe(String username) {
        // Timeout largo para mantener la conexión (por ejemplo, 30 minutos)
        SseEmitter emitter = new SseEmitter(Duration.ofMinutes(30).toMillis());
        emittersByUser.computeIfAbsent(username, k -> new ArrayList<>()).add(emitter);

        emitter.onCompletion(() -> removeEmitter(username, emitter));
        emitter.onTimeout(() -> removeEmitter(username, emitter));
        emitter.onError(e -> removeEmitter(username, emitter));

        // Enviar estado inicial (conteo de no leídas)
        try {
            long unread = countUnread(username);
            emitter.send(SseEmitter.event()
                    .name("unreadCount")
                    .data(unread, MediaType.APPLICATION_JSON));
        } catch (IOException ignored) { }

        return emitter;
    }

    private void removeEmitter(String username, SseEmitter emitter) {
        var list = emittersByUser.get(username);
        if (list != null) {
            list.remove(emitter);
        }
    }

    private void dispatch(String username, String eventName, Object data) {
        var list = emittersByUser.get(username);
        if (list == null || list.isEmpty()) return;
        List<SseEmitter> toRemove = new ArrayList<>();
        for (SseEmitter emitter : list) {
            try {
                emitter.send(SseEmitter.event().name(eventName).data(data, MediaType.APPLICATION_JSON));
            } catch (IOException e) {
                toRemove.add(emitter);
            }
        }
        if (!toRemove.isEmpty()) {
            list.removeAll(toRemove);
        }
    }

    @Transactional
    public void markAsRead(String username, Long id) {
        notificationRepository.findByIdAndUsername(id, username).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
        // Enviar conteo actualizado
        dispatch(username, "unreadCount", countUnread(username));
    }

    @Transactional
    public void markAllAsRead(String username) {
        notificationRepository.markAllAsReadByUsername(username);
        // Enviar conteo actualizado
        dispatch(username, "unreadCount", 0);
    }

    @Transactional
    public Notification create(Notification notification) {
        if (notification.getUsername() == null || notification.getUsername().isBlank()) {
            throw new IllegalArgumentException("username es requerido para la notificación");
        }
        if (notification.getType() == null) {
            notification.setType("general");
        }
        Notification saved = notificationRepository.save(notification);
        // Notificar al usuario suscrito
        dispatch(saved.getUsername(), "notification", saved);
        dispatch(saved.getUsername(), "unreadCount", countUnread(saved.getUsername()));
        return saved;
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
        Notification saved = notificationRepository.save(n);
        // Notificar al usuario suscrito
        dispatch(username, "notification", saved);
        dispatch(username, "unreadCount", countUnread(username));
        return saved;
    }

    @Transactional
    public void deleteNotification(String username, Long id) {
        notificationRepository.findByIdAndUsername(id, username).ifPresent(notification -> {
            notificationRepository.delete(notification);
            // Actualizar contador después de borrar
            dispatch(username, "unreadCount", countUnread(username));
        });
    }
}
