package starsoverme.domain.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import starsoverme.domain.notification.entity.Notification;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByReceiverIdOrderByNotificationIdDesc(Long receiverId);

    List<Notification> findByReceiverIdAndReadFalseOrderByNotificationIdDesc(Long receiverId);

    List<Notification> findByReceiverIdAndNotificationIdGreaterThanOrderByNotificationIdAsc
            (Long receiverId,
             Long notificationId
            );

    @Modifying
    @Query("update Notification n set n.read = true " +
            "where n.receiverId = :receiverId and n.read = false")
    void readAll(Long receiverId);
}
