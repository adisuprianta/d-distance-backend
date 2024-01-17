package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.constant.ETopicActivity;
import com.enigma.D_Distance_Mobile.dto.request.*;
import com.enigma.D_Distance_Mobile.dto.response.AdminResponse;
import com.enigma.D_Distance_Mobile.entity.Admin;
import com.enigma.D_Distance_Mobile.entity.OneTimePassword;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import com.enigma.D_Distance_Mobile.repository.AdminRepository;
import com.enigma.D_Distance_Mobile.repository.UserCredentialRepository;
import com.enigma.D_Distance_Mobile.security.BCryptUtil;
import com.enigma.D_Distance_Mobile.service.ActivityLogService;
import com.enigma.D_Distance_Mobile.service.AdminService;
import com.enigma.D_Distance_Mobile.service.UserService;
import com.enigma.D_Distance_Mobile.util.ValidationUtil;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminServiceImpl implements AdminService {
    private final AdminRepository adminRepository;
    private final UserService userService;
    private final ValidationUtil validationUtil;
    private final UserCredentialRepository userCredentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final BCryptUtil bCryptUtil;
    private final ActivityLogService activityLogService;

    @Override
    public void createNew(Admin admin) {
        try {
            log.info("Start createNew");
            adminRepository.saveAndFlush(admin);
            log.info("End createNew");
        } catch (
                DataIntegrityViolationException e) {
            log.error("Error createNew: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "admin already exist");
        }
    }

    @Override
    public AdminResponse create(NewAdminRequest request) {
        try {
            log.info("Start createNew");
            validationUtil.validate(request);
            UserCredential userCredential = UserCredential.builder()
                    .role(ERole.ROLE_ADMIN)
                    .email(request.getEmail())
                    .iSenabled(request.getEnabled())
                    .build();
            userService.create(userCredential);


            Admin admin = Admin.builder()
                    .name(request.getName())
                    .phoneNumber(request.getPhoneNumber())
                    .address(request.getAddress())
                    .userCredential(userCredential)
                    .build();

            adminRepository.saveAndFlush(admin);
            log.info("End createNew");
            return mapToResponse(admin);
        } catch (DataIntegrityViolationException e) {
            log.error("Error createNew: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "admin already exist");
        }
    }

    @Override
    public AdminResponse update(UpdateAdminRequest request) {
        try {
            validationUtil.validate(request);
            Admin admin = findById(request.getId());
            admin.setAddress(request.getAddress());
            admin.setName(request.getName());
            admin.setPhoneNumber(request.getPhoneNumber());

            UpdateUserCredentialRequest updateUserCredentialRequest = UpdateUserCredentialRequest.builder()
                    .enabled(request.getEnabled())
                    .id(admin.getUserCredential().getId())
                    .email(request.getEmail())
                    .role(request.getRole())
                    .build();
            userService.update(updateUserCredentialRequest);

            adminRepository.saveAndFlush(admin);

            return mapToResponse(admin);
        }catch (DataIntegrityViolationException e) {
            log.error("Error createNew: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "admin already exist");
        }

    }

    @Override
    public AdminResponse updateByUser(UpdateUserAdminRequest request) {
        validationUtil.validate(request);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        Admin admin = findByUser(userCredential);

        admin.setAddress(request.getAddress());
        admin.setName(request.getName());
        admin.setPhoneNumber(request.getPhoneNumber());
        adminRepository.save(admin);

        userCredential.setEmail(request.getEmail());
        userCredentialRepository.save(userCredential);

        ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                .userCredential(userCredential)
                .title("Update profile")
                .eTopicActivity(ETopicActivity.ADMIN)
                .build();
        activityLogService.create(activityLogRequest);

        return mapToResponse(admin);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AdminResponse> getAll(SearchRequest request) {
        Sort.Direction direction = Sort.Direction.fromString(request.getDirection());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), direction, request.getSortBy());
        Page<Admin> admins = adminRepository.findAll(pageable);
        return admins.map(this::mapToResponse);
    }

    @Override
    public AdminResponse getById(String id) {
        Admin admin = findById(id);
        return mapToResponse(admin);
    }

    @Override
    public AdminResponse getByUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        Admin admin = adminRepository.findAdminByUserCredential(userCredential).orElseThrow(
                ()->new ResponseStatusException(HttpStatus.NOT_FOUND,"admin not found")
        );

        return mapToResponse(admin);
    }

    @Override
    public Admin findByUser(UserCredential userCredential) {
        return adminRepository.findAdminByUserCredential(userCredential).orElseThrow(
                ()->new ResponseStatusException(HttpStatus.NOT_FOUND,"admin not found")
        );
    }

    @Override
    public void changePassword(AkunChangePasswordRequest request) {
        validationUtil.validate(request);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();

        if(!passwordEncoder.matches(request.getOldPassword(), userCredential.getPassword())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"The old password is not the same");
        }

        if(!request.getNewPassword().equals(request.getConfirmPassword())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"New password and confirm password is not the same");
        }

        userCredential.setPassword(bCryptUtil.hashPassword(request.getNewPassword()));
        userCredentialRepository.save(userCredential);

        ETopicActivity eTopicActivity = ETopicActivity.NONE;
        if(userCredential.getRole() == ERole.ROLE_ADMIN){
            eTopicActivity = ETopicActivity.ADMIN;
        } else if (userCredential.getRole() == ERole.ROLE_CREDIT_ANALYST) {
            eTopicActivity = ETopicActivity.CREDIT_ANALYST;
        }

        ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                .userCredential(userCredential)
                .title("Change password")
                .eTopicActivity(eTopicActivity)
                .build();
        activityLogService.create(activityLogRequest);
    }


    private Admin findById(String id){
        return adminRepository.findById(id).orElseThrow(
                ()->new ResponseStatusException(HttpStatus.NOT_FOUND,"admin not found")
        );
    }

    private AdminResponse mapToResponse(Admin admin) {
        return AdminResponse.builder()
                .id(admin.getId())
                .enabled(admin.getUserCredential().isEnabled())
                .address(admin.getAddress())
                .role(admin.getUserCredential().getRole().name())
                .phoneNumber(admin.getPhoneNumber())
                .email(admin.getUserCredential().getEmail())
                .name(admin.getName())
                .build();
    }
}
