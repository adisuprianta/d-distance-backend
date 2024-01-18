package com.enigma.D_Distance_Mobile.dto.response;

import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.constant.ETopicActivity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ActivityLogResponse {
    private String id;
    private String idUser;
    private String userName;
    private ERole eRole;
    private String dateTime;
    private String time;
    private String title;
}
