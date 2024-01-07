package com.enigma.D_Distance_Mobile.service;

import com.enigma.D_Distance_Mobile.dto.request.NotificationRequest;
import com.enigma.D_Distance_Mobile.dto.response.NotificationResponse;
import com.enigma.D_Distance_Mobile.entity.UserCredential;

import java.util.List;

public interface NotificationService {
    NotificationResponse create(NotificationRequest request, UserCredential userCredential);
    List<NotificationResponse> getAllByUser();

}
