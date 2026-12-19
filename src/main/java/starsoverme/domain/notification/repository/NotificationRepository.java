package starsoverme.domain.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starsoverme.domain.notification.entity.Notification;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByReceiverIdOrderByNotificationIdDesc(Long receiverId);
    List<Notification> findByReceiverIdAndReadFalseOrderByNotificationIdDesc(Long receiverId);
}
