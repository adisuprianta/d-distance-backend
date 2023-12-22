package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.entity.Interest;
import com.enigma.D_Distance_Mobile.repository.InterestRepository;
import com.enigma.D_Distance_Mobile.service.InterestService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InterestServiceImpl implements InterestService {
    private final InterestRepository interestRepository;

    @Override
    public Interest findAll() {
        List<Interest> getAll = interestRepository.findAll();
        Interest interest = getAll.stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "interest not found"));
        return interest;
    }

    @PostConstruct
    private void init(){
        Interest interest = Interest.builder()
                .value(5)
                .build();
        interestRepository.save(interest);
    }

}
