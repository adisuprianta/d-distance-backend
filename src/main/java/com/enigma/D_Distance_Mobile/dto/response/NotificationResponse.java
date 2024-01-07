package com.enigma.D_Distance_Mobile.dto.response;

import com.enigma.D_Distance_Mobile.constant.EColorNotif;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NotificationResponse {
    private String id;
    private String userId;
    private String userName;
    private String dateTime;
    private String title;
    private String desc;
    private EColorNotif eColorNotif;
}
