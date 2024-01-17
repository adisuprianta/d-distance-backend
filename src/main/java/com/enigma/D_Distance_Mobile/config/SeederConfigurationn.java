package com.enigma.D_Distance_Mobile.config;

import com.enigma.D_Distance_Mobile.constant.EInstallemnt;
import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.dto.request.NewCreditAnalystRequest;
import com.enigma.D_Distance_Mobile.entity.*;
import com.enigma.D_Distance_Mobile.repository.*;
import com.enigma.D_Distance_Mobile.security.BCryptUtil;
import com.enigma.D_Distance_Mobile.service.CreditAnalystService;
import com.enigma.D_Distance_Mobile.service.InterestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class SeederConfigurationn implements CommandLineRunner {
    private final UserCredentialRepository userCredentialRepository;
    private final MerchantRepository merchantRepository;
    private final DistributorRepository distributorRepository;
    private final InvoiceRepository invoiceRepository;
    private final InsuranceRepository insuranceRepository;
    private final InterestService interestService;
    private final BCryptUtil bCryptUtil;
    private final CreditAnalystService creditAnalystService;

      private String merchantEmail = "emailmerchant@email.com";
      private String distributorEmail = "emaildistributor@email.com";
      private String creditAnalystEmail = "emailcreditanalyst@email.com";
      private String password = "password";
      private String pin = "123456";

    @Override
    public void run(String... args) throws Exception {
        Merchant merchant = createMerchat();
        Distributor distributor = createDistributor();
        createInvoice(merchant, distributor);
        createInsurance(merchant);
        createCreditAnalyst();
        log.info("Finish CommandLineRunner");
    }

    private Merchant createMerchat(){
        Optional<UserCredential> findUserCredential = userCredentialRepository.findByEmail(merchantEmail);
        if(findUserCredential.isPresent()) return null;

        UserCredential userCredential = UserCredential.builder()
            .email(merchantEmail)
            .pin(bCryptUtil.hashPassword(pin))
            .password(bCryptUtil.hashPassword(password))
            .role(ERole.ROLE_MERCHANT)
            .iSenabled(true)
            .build();
        userCredentialRepository.saveAndFlush(userCredential);

        Merchant merchant = Merchant.builder()
                .name("Nama Merchant")
                .userCredential(userCredential)
                .address("alamat merchant no. 21")
                .phoneNumber("08923812931")
                .balance(0L)
                .pan("02389128")
                .build();
        merchantRepository.saveAndFlush(merchant);
        return merchant;
    }
    private void createCreditAnalyst(){
        Optional<UserCredential> findUserCredential = userCredentialRepository.findByEmail(creditAnalystEmail);
        if(findUserCredential.isPresent()) return;

        NewCreditAnalystRequest newCreditAnalystRequest = NewCreditAnalystRequest.builder()
                .email(creditAnalystEmail)
                .name("User Credit Analyst")
                .address("alamat merchant no. 66")
                .phoneNumber("08965161821")
                .enabled(true)
                .build();
        creditAnalystService.create(newCreditAnalystRequest);
    }
    private Distributor createDistributor(){
        Optional<UserCredential> findUserCredential = userCredentialRepository.findByEmail(distributorEmail);
        if(findUserCredential.isPresent()) return null;

        UserCredential userCredential = UserCredential.builder()
                .email(distributorEmail)
                .pin(bCryptUtil.hashPassword(pin))
                .password(bCryptUtil.hashPassword(password))
                .role(ERole.ROLE_DISTRIBUTOR)
                .iSenabled(true)
                .build();
        userCredentialRepository.saveAndFlush(userCredential);

        Distributor distributor = Distributor.builder()
                .userCredential(userCredential)
                .name("Nama Distributor")
                .companyId("D001")
                .phoneNumber("08928273871")
                .address("alamat distributor no. 41")
                .pan("72917201")
                .build();
        distributorRepository.saveAndFlush(distributor);
        return distributor;
    }
    private void createInvoice(Merchant merchant, Distributor distributor){
        List<Invoice> allByMerchant = invoiceRepository.findAllByMerchant(merchant);
        System.out.println("line 95");
        System.out.println(merchant);

        if(merchant != null && allByMerchant.isEmpty()){
            Interest interestResponse = interestService.findById();

            Invoice invoice = Invoice.builder()
                    .title("Contoh Invoice")
                    .merchant(merchant)
                    .distributor(distributor)
                    .totalAmount(2190000L)
                    .waktuPengajuan(LocalDate.parse("2023-12-01"))
                    .dueDate(LocalDate.parse("2023-12-07"))
                    .interest(interestResponse.getValue())
                    .approval(EInstallemnt.DALAM_PROSES)
                    .build();
            invoiceRepository.saveAndFlush(invoice);
        }

    }
    private void createInsurance(Merchant merchant){
        List<Insurance> allByMerchant = insuranceRepository.findAllByMerchant(merchant);
        if(merchant != null && allByMerchant.isEmpty()){
            Insurance insurance = Insurance.builder()
                    .merchant(merchant)
                    .statusSurvey(EInstallemnt.DALAM_PROSES)
                    .waktuPengajuan(LocalDateTime.now())
                    .limitKredit(0L)
                    .build();
            insuranceRepository.saveAndFlush(insurance);
        }
    }

}
