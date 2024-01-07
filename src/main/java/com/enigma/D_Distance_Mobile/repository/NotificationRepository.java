package com.enigma.D_Distance_Mobile.repository;

import com.enigma.D_Distance_Mobile.entity.Notification;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, String> {
    List<Notification> findActivityLogByUserCredential(UserCredential userCredential);
}
