package com.enigma.D_Distance_Mobile.entity;

import com.enigma.D_Distance_Mobile.constant.EInstallemnt;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "t_invoice")
public class Invoice {
    @Id
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @GeneratedValue(generator = "uuid")
    private String id;
    private String title;

    @ManyToOne
    @JoinColumn(name = "merchant_id")
    @JsonBackReference
    private Merchant merchant;

    @ManyToOne
    @JoinColumn(name = "distirbutor_id")
    @JsonBackReference
    private Distributor distributor;

    @Column(name = "total_amount")
    private Long totalAmount;

    @CreatedDate
    @Column(updatable = false,name = "waktu_pengajuan")
    private LocalDate waktuPengajuan;
    @Column(name = "due_date")
    private LocalDate dueDate;
    private LocalDate dueDateAfterApproval;

    @Column(name = "physical_invoice")
    private String physicalInvoice;

    @Column
    private Integer interest;

    @Column
    private Long penalty;


    private Boolean installment;

    @Column
    private String rejection;
    @Column(name = "remaining_occurence")
    private Integer remainingOccurence;

    @Column
    @Enumerated(EnumType.STRING)
    private EInstallemnt approval;

    private LocalDate approvalDate;

    @OneToMany(mappedBy = "invoice")
    @JsonManagedReference
    private List<Payment> payment;
}
