package com.enigma.D_Distance_Mobile.service;

import com.enigma.D_Distance_Mobile.dto.request.*;
import com.enigma.D_Distance_Mobile.dto.response.DistributorResponse;
import com.enigma.D_Distance_Mobile.entity.Distributor;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import org.springframework.data.domain.Page;

import java.util.List;

public interface DistributorService {
    DistributorResponse create (NewDistributorRequest request);

    DistributorResponse update (UpdateDistributorRequest request);
    DistributorResponse updateByUser(UpdateUserDistributorRequest request);
    Page<DistributorResponse> findAll(SearchRequest request);
    List<DistributorResponse> findAllByUserLogin();
    DistributorResponse getById(String id);
    Distributor getDistributorById(String id);
    DistributorResponse getByUser();
    Distributor findByUser(UserCredential userCredential);
    void sendOtp();
    void changePassword(ChangePasswordDistributorRequest request);
}
