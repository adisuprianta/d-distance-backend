package com.enigma.D_Distance_Mobile.repository;

import com.enigma.D_Distance_Mobile.entity.Insurance;
import com.enigma.D_Distance_Mobile.entity.Merchant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InsuranceRepository extends JpaRepository<Insurance,String> , JpaSpecificationExecutor<Insurance> {
    Page<Insurance> findAllByMerchant(Merchant merchant, Pageable pageable);
    List<Insurance> findAllByMerchant(Merchant merchant);
}
