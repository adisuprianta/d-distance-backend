package com.enigma.D_Distance_Mobile.controller;

import com.enigma.D_Distance_Mobile.dto.request.PaymentPinRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdatePaymentRequest;
import com.enigma.D_Distance_Mobile.dto.response.CommonResponse;
import com.enigma.D_Distance_Mobile.dto.response.PaymentResponse;
import com.enigma.D_Distance_Mobile.service.PaymentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@RequestMapping("/api/payment")
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/send/token")
    public ResponseEntity<?> sendToken(@RequestBody PaymentPinRequest request){
        paymentService.sendOtp(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully send token")
                .statusCode(HttpStatus.OK.value())
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    @PutMapping
    public ResponseEntity<?> updatePayment(@RequestBody UpdatePaymentRequest request){
        PaymentResponse paymentResponse = paymentService.monthlyPayment(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully monthly payment")
                .statusCode(HttpStatus.OK.value())
                .data(paymentResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    @PutMapping("/paidOff")
    public ResponseEntity<?> paidOff(@RequestBody UpdatePaymentRequest request){
        PaymentResponse paymentResponse = paymentService.payTheRemainingBill(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully managed to pay the remaining debt")
                .statusCode(HttpStatus.OK.value())
                .data(paymentResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping("/{id}/invoice")
    public ResponseEntity<?> findAllByInvoice(@PathVariable String id){
        List<PaymentResponse> paymentResponses = paymentService.getAllByInvoice(id);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get all by invoice")
                .statusCode(HttpStatus.OK.value())
                .data(paymentResponses)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable String id){
        PaymentResponse paymentResponse = paymentService.findById(id);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get payment by id")
                .statusCode(HttpStatus.OK.value())
                .data(paymentResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }


}
