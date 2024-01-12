package com.enigma.D_Distance_Mobile.service;

import com.enigma.D_Distance_Mobile.dto.request.*;
import com.enigma.D_Distance_Mobile.dto.response.AdminResponse;
import com.enigma.D_Distance_Mobile.entity.Admin;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AdminService {
    void createNew(Admin admin);
    AdminResponse create (NewAdminRequest request);
    AdminResponse update(UpdateAdminRequest request);
    AdminResponse updateByUser(UpdateUserAdminRequest request);
    Page<AdminResponse> getAll(SearchRequest request);
    AdminResponse getById(String id);
    AdminResponse getByUser();
    Admin findByUser(UserCredential userCredential);
    void changePassword(AkunChangePasswordRequest request);
}
