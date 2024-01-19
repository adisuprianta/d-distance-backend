package com.enigma.D_Distance_Mobile.repository;

import com.enigma.D_Distance_Mobile.constant.EInstallemnt;
import com.enigma.D_Distance_Mobile.entity.Distributor;
import com.enigma.D_Distance_Mobile.entity.Invoice;
import com.enigma.D_Distance_Mobile.entity.Merchant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, String>, JpaSpecificationExecutor<Invoice> {
    List<Invoice> findAllByMerchant(Merchant merchant);
    List<Invoice> findAllByApproval(EInstallemnt installemnt);
    List<Invoice> findAllByMerchantAndDistributorAndApproval(Merchant merchant,Distributor distributor,EInstallemnt installemnt);
    Page<Invoice> findAllByMerchant(Merchant merchant, Pageable pageable);
    List<Invoice> findAllByDistributor(Distributor distributor);
    Page<Invoice> findAllByDistributor(Distributor distributor,Pageable pageable);
}
