package com.enigma.D_Distance_Mobile.service;

import com.enigma.D_Distance_Mobile.dto.request.AkunChangePasswordRequest;
import com.enigma.D_Distance_Mobile.dto.request.NewAdminRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateAdminRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateUserAdminRequest;
import com.enigma.D_Distance_Mobile.dto.response.AdminResponse;
import com.enigma.D_Distance_Mobile.entity.Admin;
import com.enigma.D_Distance_Mobile.entity.UserCredential;

import java.util.List;

public interface AdminService {
    void createNew(Admin admin);
    AdminResponse create (NewAdminRequest request);
    AdminResponse update(UpdateAdminRequest request);
    AdminResponse updateByUser(UpdateUserAdminRequest request);
    List<AdminResponse> getAll();
    AdminResponse getById(String id);
    AdminResponse getByUser();
    Admin findByUser(UserCredential userCredential);
    void changePassword(AkunChangePasswordRequest request);
}
