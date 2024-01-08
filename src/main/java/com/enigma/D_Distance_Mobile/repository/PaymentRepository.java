package com.enigma.D_Distance_Mobile.repository;

import com.enigma.D_Distance_Mobile.entity.Invoice;
import com.enigma.D_Distance_Mobile.entity.Payment;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment,String> {
    List<Payment> findAllByInvoice(Invoice invoice);
    List<Payment> findAllByInvoice(Invoice invoice, Sort sort);
}
