package com.example.app.payexample.service.impl;

import com.example.app.payexample.config.properties.VNPayProperties;
import com.example.app.payexample.constant.Constant;
import com.example.app.payexample.constant.enums.MessageStatus;
import com.example.app.payexample.constant.enums.VNPayParams;
import com.example.app.payexample.domain.BaseResponse;
import com.example.app.payexample.entity.OrderEntity;
import com.example.app.payexample.exception.BadRequestException;
import com.example.app.payexample.repository.OrderRepository;
import com.example.app.payexample.service.VNPayService;
import com.example.app.payexample.util.VNPayUtil;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class VNPayServiceImpl implements VNPayService {

    private final OrderRepository orderRepository;
    private final VNPayProperties vnPayProperties;
    private final MessageSource messageSource;

    @Override
    public byte[] createPayment(String orderId, String ipAddress) throws Exception {

        Map<String, String> vnpParams = new HashMap<>();
        this.buildVnpParams(vnpParams, orderId, ipAddress);

        String paymentUrl = VNPayUtil.createPaymentUrl(vnpParams,
                vnPayProperties.getHashSecret(), vnPayProperties.getPaymentUrl());
        log.info("Payment URL: {}", paymentUrl);

        // Generate QR image
        QRCodeWriter qrWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrWriter.encode(paymentUrl, BarcodeFormat.QR_CODE, 350, 350);

        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);

        return pngOutputStream.toByteArray();
    }

    @Override
    public BaseResponse<String> paymentReturn(HttpServletRequest request) {
        Map<String, String> vnpParams = new HashMap<>();
        request.getParameterMap().forEach((key, value) -> vnpParams.put(key, value[0]));

        String vnpSecureHash = request.getParameter(VNPayParams.VNP_SECURE_HASH.getValue());

        BaseResponse<String> response = new BaseResponse<>();
        try {
            boolean isValid = VNPayUtil.validateSignature(vnpParams, vnpSecureHash, vnPayProperties.getHashSecret());
            if (isValid) {
                String vnpResponseCode = vnpParams.get(VNPayParams.VNP_RESPONSE_CODE.getValue());
                return buildVNPayTransResponse(vnpResponseCode, response);
            } else {
                response.setCode(MessageStatus.FAIL.getCode());
                response.setMessage("Chữ ký không hợp lệ.");
            }
        } catch (Exception e) {
            log.error("Error validating VNPay signature: {}", e.getMessage());
            response.setCode(MessageStatus.FAIL.getCode());
            response.setMessage("Có lỗi khi kiểm tra chữ ký!");
        }
        return response;
    }

    private void buildVnpParams(Map<String, String> vnpParams, String orderId, String ipAddress) {

        String dateNow = LocalDateTime.now().format(Constant.BASIC_ISO_DATE);

        // Tạo mã giao dịch không trùng trong ngày tại VNPay
        String txnRef = vnPayProperties.getTmnCode() + dateNow;

        OrderEntity orderEntity = orderRepository.findById(orderId)
                .orElseThrow(() -> new BadRequestException("Order not found!"));

        vnpParams.put(VNPayParams.VNP_VERSION.getValue(), "2.1.0");
        vnpParams.put(VNPayParams.VNP_COMMAND.getValue(), "pay");
        vnpParams.put(VNPayParams.VNP_TMN_CODE.getValue(), vnPayProperties.getTmnCode());
        vnpParams.put(VNPayParams.VNP_AMOUNT.getValue(),
                String.valueOf(orderEntity.getTotalAmount().longValue() * 100));
        vnpParams.put(VNPayParams.VNP_CURR_CODE.getValue(), "VND");
        vnpParams.put(VNPayParams.VNP_IP_ADDR.getValue(), ipAddress);
        vnpParams.put(VNPayParams.VNP_LOCALE.getValue(), "vn");
        vnpParams.put(VNPayParams.VNP_ORDER_INFO.getValue(), "Pay " + txnRef);
        vnpParams.put(VNPayParams.VNP_ORDER_TYPE.getValue(), "other");
        vnpParams.put(VNPayParams.VNP_RETURN_URL.getValue(), vnPayProperties.getReturnUrl());
        vnpParams.put(VNPayParams.VNP_EXPIRE_DATE.getValue(),
                LocalDateTime.now().plusMinutes(10).format(Constant.BASIC_ISO_DATE)); // 10 minutes expiration
        vnpParams.put(VNPayParams.VNP_TXN_REF.getValue(), txnRef);
        vnpParams.put(VNPayParams.VNP_CREATE_DATE.getValue(), dateNow);
    }

    private BaseResponse<String> buildVNPayTransResponse(String vnpResponseCode, BaseResponse<String> response) {
        String message = messageSource.getMessage(Constant.VNPAY_ERROR_PREFIX + vnpResponseCode,
                null, vnpResponseCode, Locale.getDefault());
        response.setCode(vnpResponseCode);
        response.setMessage(message);
        return response;
    }
}
