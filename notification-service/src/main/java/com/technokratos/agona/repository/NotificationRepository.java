package com.technokratos.agona.repository;

import com.technokratos.agona.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;

import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {
    List<Notification> findByUserIdAndRead(String userId, boolean read);

    Page<Notification> findByUserId(String userId, Pageable pageable);

    @Query("{ 'id': ?0 }")
    @Update("{ '$set': { 'is_read': true } }")
    void markAsReadById(String id);
}
