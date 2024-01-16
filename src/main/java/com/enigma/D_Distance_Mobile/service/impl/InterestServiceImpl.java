package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.dto.request.UpdateInterestRequest;
import com.enigma.D_Distance_Mobile.dto.response.InterestResponse;
import com.enigma.D_Distance_Mobile.entity.Interest;
import com.enigma.D_Distance_Mobile.repository.InterestRepository;
import com.enigma.D_Distance_Mobile.service.InterestService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InterestServiceImpl implements InterestService {
    private final InterestRepository interestRepository;

    @Override
    public InterestResponse findOne() {
        List<Interest> getAll = interestRepository.findAll();
        Interest interest = getAll.stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "interest not found"));
        return mapToResponse(interest);
    }

    @Override
    public Interest findById() {
        Interest interest = interestRepository.findById(findOne().getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "interest not found"));
        return interest;
    }

    @Override
    public InterestResponse update(UpdateInterestRequest request) {
        Interest interest = findById();
        interest.setValue(request.getValue());
        interestRepository.save(interest);
        return mapToResponse(interest);
    }

    private InterestResponse mapToResponse(Interest interest){
        return InterestResponse.builder()
                .id(interest.getId())
                .value(interest.getValue())
                .build();
    }

    @PostConstruct
    private void init(){
        Optional<Interest> byId = interestRepository.findById("8a8ae47e8d125758018d1257606d0000");
        if (byId.isPresent()) return;
        Interest interest = Interest.builder()
                .id("8a8ae47e8d125758018d1257606d0000")
                .value(5)
                .build();
        interestRepository.save(interest);
    }

}
