package com.enigma.D_Distance_Mobile.repository;

import com.enigma.D_Distance_Mobile.constant.EInstallemnt;
import com.enigma.D_Distance_Mobile.entity.Insurance;
import com.enigma.D_Distance_Mobile.entity.Merchant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InsuranceRepository extends JpaRepository<Insurance,String> , JpaSpecificationExecutor<Insurance> {
    Page<Insurance> findAllByMerchant(Merchant merchant, Pageable pageable);
    List<Insurance> findAllByMerchant(Merchant merchant);
    List<Insurance> findAllByMerchantAndStatusSurvey(Merchant merchant,EInstallemnt installemnt);
//    Optional<Insurance> findByMerchantAndStatusSurveyAndWaktuPengajuan(Merchant merchant, EInstallemnt statusSurvey, LocalDateTime waktuPengajuan);
//    Optional<Insurance> findBYMerchantAndWaktuPengajuan
}
