package com.enigma.D_Distance_Mobile.controller;

import com.enigma.D_Distance_Mobile.dto.request.*;
import com.enigma.D_Distance_Mobile.dto.response.CommonResponse;
import com.enigma.D_Distance_Mobile.dto.response.CreditHistoryResponse;
import com.enigma.D_Distance_Mobile.dto.response.InvoiceResponse;
import com.enigma.D_Distance_Mobile.dto.response.PagingResponse;
import com.enigma.D_Distance_Mobile.service.InvoiceService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@RequestMapping("/api/invoice")
public class InvoiceController {
    private final InvoiceService invoiceService;

    @GetMapping("/email/send/token")
    public ResponseEntity<?> sendOtp() {
        invoiceService.sendOtp();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully send otp invoice request")
                .statusCode(HttpStatus.OK.value())
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('MERCHANT')")
    public ResponseEntity<?> create(
            @RequestParam MultipartFile invoice,
            @RequestParam String judul,
            @RequestParam String idDistributor,
            @RequestParam Long jumlahTagihan,

            @RequestParam String tanggalTagihan,

            @RequestParam String tanggalJatuhTempo,

            @RequestParam String otp
    ){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        NewInvoiceRequest request = NewInvoiceRequest.builder()
                .invoice(invoice)
                .judul(judul)
                .idDistributor(idDistributor)
                .jumlahTagihan(jumlahTagihan)
                .tanggalTagihan(LocalDate.parse(tanggalTagihan, formatter))
                .tanggalJatuhTempo(LocalDate.parse(tanggalJatuhTempo,formatter))
                .otp(otp)
                .build();
        InvoiceResponse invoiceResponse = invoiceService.create(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully create new invoice")
                .statusCode(HttpStatus.CREATED.value())
                .data(invoiceResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}/fileInvoice")
    @PreAuthorize("hasAnyRole('MERCHANT','DISTRIBUTOR','ADMIN','CREDIT_ANALYST')")
    public ResponseEntity<?> getSiu(@PathVariable String id){
        Resource resource = invoiceService.getInvoice(id);
        String headerValues = "attachment; filename=\"" + resource.getFilename() + "\"";
        return ResponseEntity
                .status(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_DISPOSITION, headerValues)
                .body(resource);
    }
    @GetMapping("/{id}/fileInvoice/mobile")
    @PreAuthorize("hasAnyRole('MERCHANT','DISTRIBUTOR','ADMIN','CREDIT_ANALYST')")
    public ResponseEntity<?> getSiuMobile(@PathVariable String id){
        String file = invoiceService.getInvoiceMobile(id);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get base 64 invoice by id")
                .statusCode(HttpStatus.OK.value())
                .data(file)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MERCHANT','DISTRIBUTOR','ADMIN','CREDIT_ANALYST')")
    public ResponseEntity<?> getById(@PathVariable String id){
        InvoiceResponse invoiceResponse = invoiceService.getById(id);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get invoice by id")
                .statusCode(HttpStatus.OK.value())
                .data(invoiceResponse)
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PutMapping
    @PreAuthorize("hasRole('DISTRIBUTOR')")
    public ResponseEntity<?> update(@RequestBody UpdateInvoiceRequest request){
        InvoiceResponse invoiceResponse = invoiceService.updateById(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully update invoice")
                .statusCode(HttpStatus.OK.value())
                .data(invoiceResponse)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MERCHANT','DISTRIBUTOR','ADMIN','CREDIT_ANALYST')")
    public ResponseEntity<?> getAll(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "100") Integer size,
            @RequestParam(required = false, defaultValue = "desc") String direction,
            @RequestParam(required = false, defaultValue = "waktu_pengajuan") String sortBy
    ){
        SearchRequest searchRequest = SearchRequest.builder()
                .direction(direction)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .build();
        Page<InvoiceResponse> invoiceResponses = invoiceService.getAll(searchRequest);
        PagingResponse pagingResponse = PagingResponse.builder()
                .count(invoiceResponses.getTotalElements())
                .totalPages(invoiceResponses.getTotalPages())
                .page(page)
                .size(size)
                .build();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get all invoice")
                .statusCode(HttpStatus.OK.value())
                .data(invoiceResponses.getContent())
                .paging(pagingResponse)
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
    @PostMapping("/cekTagihan")
    @PreAuthorize("hasRole('MERCHANT')")
    public ResponseEntity<?> getTenor(@RequestBody CekTagihanBulananRequest request){
        InvoiceResponse invoiceResponses = invoiceService.cekTagihanBulanan(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get all invoice")
                .statusCode(HttpStatus.OK.value())
                .data(invoiceResponses)
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
    @PostMapping("/tenor")
    @PreAuthorize("hasRole('MERCHANT')")
    public ResponseEntity<?> setTenor(@RequestBody UpdateTenorRequest request){
        InvoiceResponse invoiceResponses = invoiceService.updateTenor(request);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get all invoice")
                .statusCode(HttpStatus.OK.value())
                .data(invoiceResponses)
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping("/{id}/distributor")
    @PreAuthorize("hasRole('MERCHANT')")
    public ResponseEntity<?> getAllByDistributor(@PathVariable String id){
        List<InvoiceResponse> invoiceResponses = invoiceService.getAllByDistributor(id);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get all invoice by distributor")
                .statusCode(HttpStatus.OK.value())
                .data(invoiceResponses)
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping("/getCreditHistory")
    @PreAuthorize("hasRole('DISTRIBUTOR')")
    public ResponseEntity<?> getCreditHistory(){
        List<CreditHistoryResponse> creditHistory = invoiceService.getCreditHistory();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get all credit history by distributor")
                .statusCode(HttpStatus.OK.value())
                .data(creditHistory)
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
    @GetMapping("/{id}/merchant")
    @PreAuthorize("hasRole('DISTRIBUTOR')")
    public ResponseEntity<?> getAllByMerchant(@PathVariable String id){
        List<InvoiceResponse> invoiceResponses = invoiceService.getAllByMerchant(id);
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get all by invoice by merchant")
                .statusCode(HttpStatus.OK.value())
                .data(invoiceResponses)
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
}
