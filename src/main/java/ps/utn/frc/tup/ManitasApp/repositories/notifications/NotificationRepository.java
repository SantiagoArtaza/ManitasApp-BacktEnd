package ps.utn.frc.tup.ManitasApp.repositories.notifications;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ps.utn.frc.tup.ManitasApp.models.notifications.Notification;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUsernameOrderByCreatedAtDesc(String username);
    Optional<Notification> findByIdAndUsername(Long id, String username);
    long countByUsernameAndReadIsFalse(String username);
}

