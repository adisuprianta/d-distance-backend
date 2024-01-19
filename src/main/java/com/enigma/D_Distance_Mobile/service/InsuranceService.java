package com.enigma.D_Distance_Mobile.service;


import com.enigma.D_Distance_Mobile.dto.request.NewInsuranceRequest;
import com.enigma.D_Distance_Mobile.dto.request.SearchRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateInsuranceRequest;
import com.enigma.D_Distance_Mobile.dto.response.InsuranceResponse;
import com.enigma.D_Distance_Mobile.entity.Insurance;
import com.enigma.D_Distance_Mobile.entity.Merchant;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;

import java.util.List;

public interface InsuranceService {
    void sendOtp();
    InsuranceResponse create (NewInsuranceRequest request);
    List<Insurance> getByUser(Merchant merchant);
    Resource getKtp(String id);
    Resource getSiu(String id);
    Resource getAgunan(String id);
    String getKtpMobile(String id);
    String getSiuMobile(String id);
    String getAgunanMobile(String id);
    Page<InsuranceResponse> getAll(SearchRequest request);
    InsuranceResponse findById(String id);
    InsuranceResponse update(UpdateInsuranceRequest request);
}
