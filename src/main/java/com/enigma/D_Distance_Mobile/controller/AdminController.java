package com.enigma.D_Distance_Mobile.controller;

import com.enigma.D_Distance_Mobile.dto.request.*;
import com.enigma.D_Distance_Mobile.dto.response.AdminResponse;
import com.enigma.D_Distance_Mobile.dto.response.CommonResponse;
import com.enigma.D_Distance_Mobile.dto.response.DistributorResponse;
import com.enigma.D_Distance_Mobile.dto.response.PagingResponse;
import com.enigma.D_Distance_Mobile.service.AdminService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> save(@RequestBody NewAdminRequest request){
        AdminResponse adminResponse = adminService.create(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully create admin")
                .statusCode(HttpStatus.CREATED.value())
                .data(adminResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @PutMapping("/updateById")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@RequestBody UpdateAdminRequest request){
        AdminResponse adminResponse = adminService.update(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully update admin by id")
                .statusCode(HttpStatus.OK.value())
                .data(adminResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@RequestBody UpdateUserAdminRequest request){
        AdminResponse adminResponse = adminService.updateByUser(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully update admin by user")
                .statusCode(HttpStatus.OK.value())
                .data(adminResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','CREDIT_ANALYST')")
    public ResponseEntity<?> getAll(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "100") Integer size,
            @RequestParam(required = false, defaultValue = "asc") String direction,
            @RequestParam(required = false, defaultValue = "name") String sortBy
    ){
        SearchRequest searchRequest = SearchRequest.builder()
                .direction(direction)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .build();
        Page<AdminResponse> adminResponses = adminService.getAll(searchRequest);
        PagingResponse pagingResponse = PagingResponse.builder()
                .count(adminResponses.getTotalElements())
                .totalPages(adminResponses.getTotalPages())
                .page(page)
                .size(size)
                .build();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get all admin")
                .statusCode(HttpStatus.OK.value())
                .data(adminResponses.getContent())
                .paging(pagingResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping(path = "/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getById(@PathVariable String id){
        AdminResponse adminResponse = adminService.getById(id);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get by id")
                .statusCode(HttpStatus.OK.value())
                .data(adminResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping(path = "/my")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getByUser(){
        AdminResponse adminResponse = adminService.getByUser();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get by user")
                .statusCode(HttpStatus.OK.value())
                .data(adminResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    @PutMapping("/changePasswordByUser")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> changePasswordByUser(@RequestBody AkunChangePasswordRequest request) {
        adminService.changePassword(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully change password request")
                .statusCode(HttpStatus.OK.value())
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
}
