package com.enigma.D_Distance_Mobile.service;

import com.enigma.D_Distance_Mobile.dto.request.ChangePasswordMerchantRequest;
import com.enigma.D_Distance_Mobile.dto.request.ChangePinMerchantRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateMerchantRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateUserMerchantRequest;
import com.enigma.D_Distance_Mobile.dto.response.MerchantResponse;
import com.enigma.D_Distance_Mobile.entity.Merchant;
import com.enigma.D_Distance_Mobile.entity.UserCredential;

import java.util.List;

public interface MerchantService {
    Merchant save(Merchant merchant);
    Merchant updateBalance(UserCredential userCredential, Double balance);

    List<MerchantResponse> findAll();
    List<MerchantResponse> findAllByUserLogin();
    Merchant findByUser(UserCredential userCredential);
    MerchantResponse getByUser();
    Merchant findById(String id);
    MerchantResponse getById(String id);

    MerchantResponse update(UpdateMerchantRequest request);
    MerchantResponse updateByUser(UpdateUserMerchantRequest updateUserMerchantRequest);
    void sendOtp();
    void changePassword(ChangePasswordMerchantRequest request);
    void changePin(ChangePinMerchantRequest request);
}
