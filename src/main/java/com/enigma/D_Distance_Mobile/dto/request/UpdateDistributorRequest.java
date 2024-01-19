package com.enigma.D_Distance_Mobile.dto.request;

import com.enigma.D_Distance_Mobile.constant.ERole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateDistributorRequest {
    @NotBlank(message = "id is required")
    private String id;
    @NotBlank(message = "email is required")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$", message = "invalid email")
    private String email;
    @NotBlank(message = "name is required")
    private String companyId;
    @NotBlank(message = "name is required")
    private String name;
    @NotBlank(message = "address is required")
    private String address;
    @NotBlank(message = "phone number is required")
    @Size(min = 10, max = 13, message = "Must be between 10 and 13 character")
    private String phoneNumber;
    @NotNull(message = "enabled is required")
    private Boolean enabled;
    @NotBlank(message = "pan is required")
    private String pan;
}
