package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.constant.ETopicActivity;
import com.enigma.D_Distance_Mobile.dto.request.ActivityLogRequest;
import com.enigma.D_Distance_Mobile.dto.response.ActivityLogResponse;
import com.enigma.D_Distance_Mobile.entity.ActivityLog;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import com.enigma.D_Distance_Mobile.service.ActivityLogService;

import java.util.List;

public class ActivityLogServiceImpl implements ActivityLogService {
    @Override
    public ActivityLogResponse create(ActivityLogRequest request) {
        return null;
    }

    @Override
    public List<ActivityLogResponse> getAllByUser() {
        return null;
    }
    private ActivityLogResponse mapToResponse(ActivityLog activityLog){
//        private String idUser;
//        private String userName;
//        private ERole eRole;
//        private String dateTime;
//        private String title;


//        return ActivityLogResponse.builder()
//                .idUser(activityLog.getUserCredential().getId())
//                .userName("")
//                .eRole(activityLog.getUserCredential().getRole())
//                .dateTime(activityLog.getDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")))
//                .build();
    return null;
    }
}
