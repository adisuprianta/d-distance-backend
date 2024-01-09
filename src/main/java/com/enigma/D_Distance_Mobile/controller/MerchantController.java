package com.enigma.D_Distance_Mobile.controller;

import com.enigma.D_Distance_Mobile.dto.request.ChangePasswordMerchantRequest;
import com.enigma.D_Distance_Mobile.dto.request.ChangePinMerchantRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateMerchantRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateUserMerchantRequest;
import com.enigma.D_Distance_Mobile.dto.response.CommonResponse;
import com.enigma.D_Distance_Mobile.dto.response.MerchantResponse;
import com.enigma.D_Distance_Mobile.dto.response.MerchantResponse;
import com.enigma.D_Distance_Mobile.entity.Merchant;
import com.enigma.D_Distance_Mobile.service.MerchantService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@RequestMapping("/api/merchant")
public class MerchantController {
    private final MerchantService merchantService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','CREDIT_ANALYST','DISTRIBUTOR')")
    public ResponseEntity<?> getAllMerchant(){
        List<MerchantResponse> merchantResponses = merchantService.findAll();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get all merchant")
                .statusCode(HttpStatus.OK.value())
                .data(merchantResponses)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('DISTRIBUTOR')")
    public ResponseEntity<?> getMerchant(){
        List<MerchantResponse> merchantResponses = merchantService.findAllByUserLogin();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get all merchant")
                .statusCode(HttpStatus.OK.value())
                .data(merchantResponses)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/email/send/token")
    @PreAuthorize("hasRole('MERCHANT')")
    public ResponseEntity<?> sendOtp() {
        merchantService.sendOtp();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully send otp merchant request")
                .statusCode(HttpStatus.OK.value())
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PutMapping("/changePassword")
    @PreAuthorize("hasRole('MERCHANT')")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordMerchantRequest request) {
        merchantService.changePassword(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully change password request")
                .statusCode(HttpStatus.OK.value())
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PutMapping("/changePin")
    @PreAuthorize("hasRole('MERCHANT')")
    public ResponseEntity<?> changePin(@RequestBody ChangePinMerchantRequest request) {
        merchantService.changePin(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully change pin request")
                .statusCode(HttpStatus.OK.value())
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','CREDIT_ANALYST','DISTRIBUTOR')")
    public  ResponseEntity<?> getMerchantById(@PathVariable String id){
        MerchantResponse merchantResponse = merchantService.getById(id);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get merchant")
                .statusCode(HttpStatus.OK.value())
                .data(merchantResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping(value = "/my")
    @PreAuthorize("hasRole('MERCHANT')")
    public  ResponseEntity<?> getByUser(){
        MerchantResponse merchantResponse = merchantService.getByUser();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get merchant by user")
                .statusCode(HttpStatus.OK.value())
                .data(merchantResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @PutMapping("/updateByAdmin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateMerchant(@RequestBody UpdateMerchantRequest request){
        MerchantResponse merchantResponse = merchantService.update(request);
        CommonResponse<MerchantResponse> response = CommonResponse.<MerchantResponse>builder()
                .message("successfully update merchant")
                .statusCode(HttpStatus.OK.value())
                .data(merchantResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    @PutMapping
    @PreAuthorize("hasRole('MERCHANT')")
    public ResponseEntity<?> updateByUser(@RequestBody UpdateUserMerchantRequest request){
        MerchantResponse merchantResponse = merchantService.updateByUser(request);
        CommonResponse<MerchantResponse> response = CommonResponse.<MerchantResponse>builder()
                .message("successfully update merchant by user")
                .statusCode(HttpStatus.OK.value())
                .data(merchantResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
