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
public class DistributorResponse {
    private String id;
    private String email;
    private String companyId;
    private String name;
    private String address;
    private Boolean enabled;
    private String pan;
    private String phoneNumber;
    private Long belance;
    private EPayment status;
    private Long tagihan;
}
