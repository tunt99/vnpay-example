package com.example.app.payexample.service;

import com.example.app.payexample.domain.BaseResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface VNPayService {
    byte[] createPayment(String orderId, String ipAddress) throws Exception;

    BaseResponse<String> paymentReturn(HttpServletRequest request);

}
