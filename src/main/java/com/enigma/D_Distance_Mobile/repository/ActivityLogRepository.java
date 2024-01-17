package com.enigma.D_Distance_Mobile.repository;

import com.enigma.D_Distance_Mobile.constant.ETopicActivity;
import com.enigma.D_Distance_Mobile.entity.ActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, String>, JpaSpecificationExecutor<ActivityLog> {
    Page<ActivityLog> findAllByActivity(ETopicActivity eTopicActivity,Pageable pageable);
}
