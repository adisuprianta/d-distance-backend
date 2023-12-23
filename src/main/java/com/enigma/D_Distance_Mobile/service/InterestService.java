package com.enigma.D_Distance_Mobile.service;

import com.enigma.D_Distance_Mobile.dto.request.UpdateInterestRequest;
import com.enigma.D_Distance_Mobile.dto.response.InterestResponse;
import com.enigma.D_Distance_Mobile.entity.Interest;

public interface InterestService {
    InterestResponse findOne();
    Interest findById();
    InterestResponse update(UpdateInterestRequest request);
}
