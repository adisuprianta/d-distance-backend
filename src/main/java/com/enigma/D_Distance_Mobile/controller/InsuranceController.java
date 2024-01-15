package com.enigma.D_Distance_Mobile.controller;

import com.enigma.D_Distance_Mobile.dto.request.NewInsuranceRequest;
import com.enigma.D_Distance_Mobile.dto.request.SearchRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateInsuranceRequest;
import com.enigma.D_Distance_Mobile.dto.response.CommonResponse;
import com.enigma.D_Distance_Mobile.dto.response.InsuranceResponse;
import com.enigma.D_Distance_Mobile.dto.response.PagingResponse;
import com.enigma.D_Distance_Mobile.service.InsuranceService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@RequestMapping("/api/insurance")
public class InsuranceController {
    private final InsuranceService insuranceService;

    @GetMapping("/email/send/token")
    @PreAuthorize("hasRole('MERCHANT')")
    public ResponseEntity<?> sendOtp() {
        insuranceService.sendOtp();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully send otp insurance request")
                .statusCode(HttpStatus.OK.value())
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('MERCHANT','CREDIT_ANALYST','ADMIN')")
    public ResponseEntity<?> getAll(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "100") Integer size,
            @RequestParam(required = false, defaultValue = "asc") String direction,
            @RequestParam(required = false, defaultValue = "status_survey") String sortBy
    ){
        SearchRequest searchRequest = SearchRequest.builder()
                .direction(direction)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .build();
        Page<InsuranceResponse> insuranceResponses = insuranceService.getAll(searchRequest);
        PagingResponse pagingResponse = PagingResponse.builder()
                .count(insuranceResponses.getTotalElements())
                .totalPages(insuranceResponses.getTotalPages())
                .page(page)
                .size(size)
                .build();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get all insurance")
                .statusCode(HttpStatus.OK.value())
                .data(insuranceResponses.getContent())
                .paging(pagingResponse)
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CREDIT_ANALYST','ADMIN','MERCHANT')")
    public ResponseEntity<?> getById(@PathVariable String id){
        InsuranceResponse insuranceResponse = insuranceService.findById(id);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get insurance by id")
                .statusCode(HttpStatus.OK.value())
                .data(insuranceResponse)
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('MERCHANT')")
    public ResponseEntity<?> createInsurance(
            @RequestParam MultipartFile ktp,
                @RequestParam MultipartFile agunan,
            @RequestParam MultipartFile siu,
            @RequestParam String otp
    ) {
        NewInsuranceRequest request = NewInsuranceRequest.builder()
                .ktp(ktp)
                .otp(otp)
                .siu(siu)
                .agunan(agunan)
                .build();
        InsuranceResponse insuranceResponse = insuranceService.create(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully create new insurance")
                .statusCode(HttpStatus.CREATED.value())
                .data(insuranceResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @GetMapping("/{id}/ktp/mobile")
    @PreAuthorize("hasAnyRole('MERCHANT','ADMIN','CREDIT_ANALYST')")
    public ResponseEntity<?> getKtpMobile(@PathVariable String id){
        String file = insuranceService.getKtpMobile(id);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get base 64 ktp by id insurance")
                .statusCode(HttpStatus.OK.value())
                .data(file)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping("/{id}/siu/mobile")
    @PreAuthorize("hasAnyRole('MERCHANT','ADMIN','CREDIT_ANALYST')")
    public ResponseEntity<?> getSiuMobile(@PathVariable String id){
        String file = insuranceService.getSiuMobile(id);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get base 64 siu by id insurance")
                .statusCode(HttpStatus.OK.value())
                .data(file)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping("/{id}/agunan/mobile")
    @PreAuthorize("hasAnyRole('MERCHANT','ADMIN','CREDIT_ANALYST')")
    public ResponseEntity<?> getAgunanMobile(@PathVariable String id){
        String file = insuranceService.getAgunanMobile(id);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get base 64 agunan by id insurance")
                .statusCode(HttpStatus.OK.value())
                .data(file)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/{id}/ktp")
    @PreAuthorize("hasAnyRole('MERCHANT','ADMIN','CREDIT_ANALYST')")
    public ResponseEntity<?> getKtp(@PathVariable String id){
        Resource resource = insuranceService.getKtp(id);
        String headerValues = "attachment; filename=\"" + resource.getFilename() + "\"";
        return ResponseEntity
                .status(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_DISPOSITION, headerValues)
                .body(resource);
    }
    @GetMapping("/{id}/siu")
    @PreAuthorize("hasAnyRole('MERCHANT','ADMIN','CREDIT_ANALYST')")
    public ResponseEntity<?> getSiu(@PathVariable String id){
        Resource resource = insuranceService.getSiu(id);
        String headerValues = "attachment; filename=\"" + resource.getFilename() + "\"";
        return ResponseEntity
                .status(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_DISPOSITION, headerValues)
                .body(resource);
    }
    @GetMapping("/{id}/agunan")
    @PreAuthorize("hasAnyRole('MERCHANT','ADMIN','CREDIT_ANALYST')")
    public ResponseEntity<?> getAgunan(@PathVariable String id){
        Resource resource = insuranceService.getAgunan(id);
        String headerValues = "attachment; filename=\"" + resource.getFilename() + "\"";
        return ResponseEntity
                .status(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_DISPOSITION, headerValues)
                .body(resource);
    }
    @PutMapping
    @PreAuthorize("hasAnyRole('CREDIT_ANALYST','ADMIN')")
    public ResponseEntity<?> update(@RequestBody UpdateInsuranceRequest request){
        InsuranceResponse insuranceResponse = insuranceService.update(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully update insurance")
                .statusCode(HttpStatus.OK.value())
                .data(insuranceResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
