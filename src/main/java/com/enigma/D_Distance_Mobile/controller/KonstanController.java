package com.enigma.D_Distance_Mobile.controller;

import com.enigma.D_Distance_Mobile.dto.request.UpdateInterestRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateKonstantRequest;
import com.enigma.D_Distance_Mobile.dto.response.CommonResponse;
import com.enigma.D_Distance_Mobile.dto.response.InterestResponse;
import com.enigma.D_Distance_Mobile.dto.response.KonstanResponse;
import com.enigma.D_Distance_Mobile.service.InterestService;
import com.enigma.D_Distance_Mobile.service.KonstanService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@RequestMapping("/api/konstan")
public class KonstanController {
    private final KonstanService konstanService;

    @GetMapping
    public ResponseEntity<?> findOne(){
        KonstanResponse konstanResponse = konstanService.findOne();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get interest")
                .statusCode(HttpStatus.OK.value())
                .data(konstanResponse)
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PutMapping
    public ResponseEntity<?> update(@RequestBody UpdateKonstantRequest request){
        KonstanResponse konstanResponse = konstanService.update(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully update interest")
                .statusCode(HttpStatus.OK.value())
                .data(konstanResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
