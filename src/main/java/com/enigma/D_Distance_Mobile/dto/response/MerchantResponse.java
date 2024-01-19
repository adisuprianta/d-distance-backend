package com.enigma.D_Distance_Mobile.dto.response;

import com.enigma.D_Distance_Mobile.constant.EPayment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MerchantResponse {
    private String id;
    private String sisaLimit;
    private String email;
    private String name;
    private String address;
    private String pan;
    private String phoneNumber;
    private Boolean enabled;
    private Long balance;
    private EPayment status;
    private Long limit;
}
