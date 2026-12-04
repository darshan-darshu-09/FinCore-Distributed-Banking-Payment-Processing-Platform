package com.fincore.notification.service;

import com.fincore.notification.dto.NotificationResponse;
import com.fincore.notification.entity.Notification;
import com.fincore.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void createAndDispatch(Long userId,
                                  String transactionReference,
                                  String eventType,
                                  String title,
                                  String message) {
        Notification notification = new Notification(userId, transactionReference, eventType, title, message);
        repository.save(notification);

        // Simulated email & console dispatch for local portfolio demonstration
        log.info("[FINCORE EMAIL SIM] To User #{} | {} | Ref={} | {}",
                userId, title, transactionReference, message);
    }

    public List<NotificationResponse> getUserNotifications(Long userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<NotificationResponse> getAllNotifications() {
        return repository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public NotificationResponse markAsRead(Long notificationId) {
        Notification notification = repository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + notificationId));
        notification.setRead(true);
        return toResponse(repository.save(notification));
    }

    private NotificationResponse toResponse(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getUserId(),
                n.getTransactionReference(),
                n.getEventType(),
                n.getTitle(),
                n.getMessage(),
                n.getChannel(),
                n.isRead(),
                n.getCreatedAt()
        );
    }
}