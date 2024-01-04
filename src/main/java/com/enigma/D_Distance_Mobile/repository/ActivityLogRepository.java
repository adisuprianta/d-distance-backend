package com.enigma.D_Distance_Mobile.repository;

import com.enigma.D_Distance_Mobile.entity.ActivityLog;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, String> {
    List<ActivityLog> findActivityLogByUserCredential(UserCredential userCredential);
}
