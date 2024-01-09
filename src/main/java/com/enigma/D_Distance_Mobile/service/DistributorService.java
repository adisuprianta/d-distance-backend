package com.enigma.D_Distance_Mobile.service;

import com.enigma.D_Distance_Mobile.dto.request.ChangePasswordDistributorRequest;
import com.enigma.D_Distance_Mobile.dto.request.NewDistributorRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateDistributorRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateUserDistributorRequest;
import com.enigma.D_Distance_Mobile.dto.response.DistributorResponse;
import com.enigma.D_Distance_Mobile.entity.Distributor;
import com.enigma.D_Distance_Mobile.entity.UserCredential;

import java.util.List;

public interface DistributorService {
    DistributorResponse create (NewDistributorRequest request);

    DistributorResponse update (UpdateDistributorRequest request);
    DistributorResponse updateByUser(UpdateUserDistributorRequest request);
    List<DistributorResponse> findAll();
    List<DistributorResponse> findAllByUserLogin();
    DistributorResponse getById(String id);
    Distributor getDistributorById(String id);
    DistributorResponse getByUser();
    Distributor findByUser(UserCredential userCredential);
    void sendOtp();
    void changePassword(ChangePasswordDistributorRequest request);
}
