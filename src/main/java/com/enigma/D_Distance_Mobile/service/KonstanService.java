package com.enigma.D_Distance_Mobile.service;

import com.enigma.D_Distance_Mobile.dto.request.UpdateInterestRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateKonstantRequest;
import com.enigma.D_Distance_Mobile.dto.response.InterestResponse;
import com.enigma.D_Distance_Mobile.dto.response.KonstanResponse;
import com.enigma.D_Distance_Mobile.entity.Konstan;

public interface KonstanService {
    KonstanResponse findOne();
    Konstan findById();
    KonstanResponse update(UpdateKonstantRequest request);
}
