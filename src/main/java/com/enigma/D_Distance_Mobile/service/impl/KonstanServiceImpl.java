package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.dto.request.UpdateKonstantRequest;
import com.enigma.D_Distance_Mobile.dto.response.InterestResponse;
import com.enigma.D_Distance_Mobile.dto.response.KonstanResponse;
import com.enigma.D_Distance_Mobile.entity.Interest;
import com.enigma.D_Distance_Mobile.entity.Konstan;
import com.enigma.D_Distance_Mobile.repository.KonstanRepository;
import com.enigma.D_Distance_Mobile.service.KonstanService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class KonstanServiceImpl implements KonstanService {
    private final KonstanRepository konstanRepository;
    @Override
    public KonstanResponse findOne() {
        Konstan konstan = getKonstan();
        return mapToResponse(konstan);
    }

    private Konstan getKonstan() {
        List<Konstan> getAll = konstanRepository.findAll();
        return getAll.stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "interest not found"));
    }


    @Override
    public Konstan findById() {
        return konstanRepository.findById(findOne().getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "interest not found"));
    }

    @Override
    public KonstanResponse update(UpdateKonstantRequest request) {
        Konstan konstan = findById();
        konstan.setKons(request.getValue());
        konstanRepository.save(konstan);
        return mapToResponse(konstan);
    }
    @PostConstruct
    private void init(){
        Optional<Konstan> byId = konstanRepository.findById("8a8ae47e8d12759f018d1275a8ee0000");
        if (byId.isPresent()) return;
        Konstan konstan = Konstan.builder()
                .id("8a8ae47e8d12759f018d1275a8ee0000")
                .kons(0.5)
                .build();
        konstanRepository.save(konstan);
    }
    private KonstanResponse mapToResponse(Konstan konstan) {
        return KonstanResponse.builder()
                .id(konstan.getId())
                .value(konstan.getKons())
                .build();
    }
}
