package com.enigma.D_Distance_Mobile.repository;

import com.enigma.D_Distance_Mobile.entity.Distributor;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface DistributorRepository extends JpaRepository<Distributor, String>, JpaSpecificationExecutor<Distributor> {
    Optional<Distributor> findByUserCredential(UserCredential userCredential);
}
