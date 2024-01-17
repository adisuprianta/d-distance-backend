package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.constant.ETopicActivity;
import com.enigma.D_Distance_Mobile.dto.request.*;
import com.enigma.D_Distance_Mobile.dto.response.CreditAnalystResponse;
import com.enigma.D_Distance_Mobile.entity.Admin;
import com.enigma.D_Distance_Mobile.entity.CreditAnalyst;
import com.enigma.D_Distance_Mobile.entity.Distributor;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import com.enigma.D_Distance_Mobile.repository.CreditAnalystRepository;
import com.enigma.D_Distance_Mobile.repository.UserCredentialRepository;
import com.enigma.D_Distance_Mobile.security.BCryptUtil;
import com.enigma.D_Distance_Mobile.service.ActivityLogService;
import com.enigma.D_Distance_Mobile.service.CreditAnalystService;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreditAnalystServiceImpl implements CreditAnalystService {
    private final CreditAnalystRepository creditAnalystRepository;
    private final ValidationUtil validationUtil;
    private final BCryptUtil bCryptUtil;
    private final UserService userService;
    private final UserCredentialRepository userCredentialRepository;
    private final ActivityLogService activityLogService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CreditAnalystResponse create(NewCreditAnalystRequest request) {
        try {
            log.info("Start createNew");
            validationUtil.validate(request);
            UserCredential userCredential = UserCredential.builder()
                    .email(request.getEmail())
                    .role(ERole.ROLE_CREDIT_ANALYST)
                    .iSenabled(request.getEnabled())
                    .build();


            userService.create(userCredential);

            CreditAnalyst creditAnalyst = CreditAnalyst.builder()
                    .name(request.getName())
                    .phoneNumber(request.getPhoneNumber())
                    .address(request.getAddress())
                    .userCredential(userCredential)
                    .build();
            creditAnalystRepository.saveAndFlush(creditAnalyst);

            return mapToResponse(creditAnalyst);
        }catch (DataIntegrityViolationException e){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "credit analyst already exist");
        }
    }



    @Override
    public CreditAnalystResponse update(UpdateCreditAnalystRequest request) {
        try {
            validationUtil.validate(request);
            CreditAnalyst creditAnalyst = findById(request.getId());
            creditAnalyst.setAddress(request.getAddress());
            creditAnalyst.setName(request.getName());
            creditAnalyst.setPhoneNumber(request.getPhoneNumber());

            UpdateUserCredentialRequest updateUserCredentialRequest = UpdateUserCredentialRequest.builder()
                    .enabled(request.getEnabled())
                    .id(creditAnalyst.getUserCredential().getId())
                    .role(request.getRole())
                    .email(request.getEmail())
                    .build();
            userService.update(updateUserCredentialRequest);

            creditAnalystRepository.saveAndFlush(creditAnalyst);
            return mapToResponse(creditAnalyst);
        }catch (DataIntegrityViolationException e){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "credit analyst already exist");
        }
    }

    @Transactional(readOnly = true)
    @Override
    public Page<CreditAnalystResponse> getAll(SearchRequest request) {

        Sort.Direction direction = Sort.Direction.fromString(request.getDirection());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), direction, request.getSortBy());
        Page<CreditAnalyst> creditAnalysts = creditAnalystRepository.findAll(pageable);
        return creditAnalysts.map(this::mapToResponse);
    }

    @Override
    public CreditAnalystResponse getById(String id) {
        CreditAnalyst creditAnalyst = findById(id);
        return mapToResponse(creditAnalyst);
    }

    @Override
    public CreditAnalystResponse getByUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();

        CreditAnalyst creditAnalyst = creditAnalystRepository.findByUserCredential(userCredential).orElseThrow(
                ()->new ResponseStatusException(HttpStatus.NOT_FOUND,"admin not found")
        );

        return mapToResponse(creditAnalyst);
    }

    @Override
    public CreditAnalystResponse updateByUser(UpdateUserCreditAnalystRequest request) {
        validationUtil.validate(request);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();

        CreditAnalyst creditAnalyst = creditAnalystRepository.findByUserCredential(userCredential).orElseThrow(
                ()->new ResponseStatusException(HttpStatus.NOT_FOUND,"admin not found")
        );

        creditAnalyst.setAddress(request.getAddress());
        creditAnalyst.setName(request.getName());
        creditAnalyst.setPhoneNumber(request.getPhoneNumber());
        creditAnalystRepository.save(creditAnalyst);

        userCredential.setEmail(request.getEmail());
        userCredentialRepository.save(userCredential);

        ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                .userCredential(userCredential)
                .title("Update profile")
                .eTopicActivity(ETopicActivity.CREDIT_ANALYST)
                .build();
        activityLogService.create(activityLogRequest);

        return mapToResponse(creditAnalyst);
    }

    private CreditAnalyst findById(String id){
        return creditAnalystRepository.findById(id).orElseThrow(
                ()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"credit analyst not found")
        );
    }
    private CreditAnalystResponse mapToResponse(CreditAnalyst creditAnalyst) {

        return CreditAnalystResponse.builder()
                .id(creditAnalyst.getId())
                .role(creditAnalyst.getUserCredential().getRole().name())
                .name(creditAnalyst.getName())
                .phoneNumber(creditAnalyst.getPhoneNumber())
                .address(creditAnalyst.getAddress())
                .email(creditAnalyst.getUserCredential().getEmail())
                .enabled(creditAnalyst.getUserCredential().isEnabled())
                .build();
    }
}
