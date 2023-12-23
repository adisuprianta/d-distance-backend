package com.enigma.D_Distance_Mobile.controller;

import com.enigma.D_Distance_Mobile.dto.request.UpdateInterestRequest;
import com.enigma.D_Distance_Mobile.dto.response.CommonResponse;
import com.enigma.D_Distance_Mobile.dto.response.InsuranceResponse;
import com.enigma.D_Distance_Mobile.dto.response.InterestResponse;
import com.enigma.D_Distance_Mobile.service.InterestService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@RequestMapping("/api/interest")
public class InterestController {
    private final InterestService interestService;

    @GetMapping
    public ResponseEntity<?> findOne(){
        InterestResponse interestResponse = interestService.findOne();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get interest")
                .statusCode(HttpStatus.OK.value())
                .data(interestResponse)
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PutMapping
    public ResponseEntity<?> update(@RequestBody UpdateInterestRequest request){
        InterestResponse interestResponse = interestService.update(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully update interest")
                .statusCode(HttpStatus.OK.value())
                .data(interestResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
