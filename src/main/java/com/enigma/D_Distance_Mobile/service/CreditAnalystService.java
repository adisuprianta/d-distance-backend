package com.enigma.D_Distance_Mobile.service;

import com.enigma.D_Distance_Mobile.dto.request.NewCreditAnalystRequest;
import com.enigma.D_Distance_Mobile.dto.request.SearchRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateCreditAnalystRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateUserCreditAnalystRequest;
import com.enigma.D_Distance_Mobile.dto.response.CreditAnalystResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface CreditAnalystService {
    CreditAnalystResponse create (NewCreditAnalystRequest request);
    CreditAnalystResponse update (UpdateCreditAnalystRequest request);
    Page<CreditAnalystResponse> getAll(SearchRequest request);
    CreditAnalystResponse getById(String id);
    CreditAnalystResponse getByUser();
    CreditAnalystResponse updateByUser(UpdateUserCreditAnalystRequest request);

}
