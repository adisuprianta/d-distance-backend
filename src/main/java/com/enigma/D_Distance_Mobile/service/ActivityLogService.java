package com.enigma.D_Distance_Mobile.service;

import com.enigma.D_Distance_Mobile.dto.request.ActivityLogRequest;
import com.enigma.D_Distance_Mobile.dto.response.ActivityLogResponse;
import com.enigma.D_Distance_Mobile.entity.UserCredential;

import java.util.List;

public interface ActivityLogService {
    ActivityLogResponse create(ActivityLogRequest request, UserCredential userCredential);
    List<ActivityLogResponse> getAllByUser();

}
