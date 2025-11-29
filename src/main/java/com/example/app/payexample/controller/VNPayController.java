package com.example.app.payexample.controller;

import com.example.app.payexample.domain.BaseResponse;
import com.example.app.payexample.service.VNPayService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pay")
@RequiredArgsConstructor
public class VNPayController {

    private final VNPayService vnPayService;

    @GetMapping(value = "get-payment-qr/{orderId}", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]>getVNPayQr(@PathVariable String orderId, HttpServletRequest httpRequest) throws Exception {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG)
                .body(vnPayService.createPayment(orderId, httpRequest.getRemoteAddr()));
    }

    @GetMapping("/return-url")
    public BaseResponse<String> paymentReturnUrl(HttpServletRequest request) {
        return vnPayService.paymentReturn(request);
    }

}
