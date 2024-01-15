package com.enigma.D_Distance_Mobile.repository;

import com.enigma.D_Distance_Mobile.entity.CreditAnalyst;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CreditAnalystRepository extends JpaRepository<CreditAnalyst,String>, JpaSpecificationExecutor<CreditAnalyst> {
    Optional<CreditAnalyst> findByUserCredential(UserCredential userCredential);
}
