package com.example.app.payexample.util;

import com.example.app.payexample.constant.enums.VNPayParams;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class VNPayUtil {
    public static String createPaymentUrl(Map<String, String> params, String vnp_HashSecret, String vnp_PayUrl) {
        // Sắp xếp tham số alphabet
        List<String> fieldNames = new ArrayList<>(params.keySet());
        Collections.sort(fieldNames);

        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();
        Iterator<String> itr = fieldNames.iterator();
        while (itr.hasNext()) {
            String fieldName = itr.next();
            String fieldValue = params.get(fieldName);
            if ((fieldValue != null) && (!fieldValue.isEmpty())) {
                //Tạo hash data
                hashData.append(fieldName);
                hashData.append('=');
                hashData.append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8));
                //Tạo query URL
                query.append(URLEncoder.encode(fieldName, StandardCharsets.UTF_8));
                query.append('=');
                query.append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8));
                if (itr.hasNext()) {
                    query.append('&');
                    hashData.append('&');
                }
            }
        }

        // Tạo Secure Hash (dùng HMACSHA512)
        String vnp_SecureHash = hmacSHA512(vnp_HashSecret, hashData.toString());

        // Gắn mã hash vào URL
        query.append("&").append(VNPayParams.VNP_SECURE_HASH.getValue()).append("=").append(vnp_SecureHash);

        // Tạo URL thanh toán
        return vnp_PayUrl + "?" + query;
    }

    public static boolean validateSignature(Map<String, String> params, String vnp_SecureHash, String secretKey) {
        Map<String, String> paramsForHash = new HashMap<>(params);
        paramsForHash.remove(VNPayParams.VNP_SECURE_HASH.getValue());

        List<String> fieldNames = new ArrayList<>(paramsForHash.keySet());
        Collections.sort(fieldNames);

        StringBuilder hashData = new StringBuilder();
        for (int i = 0; i < fieldNames.size(); i++) {
            String fieldName = fieldNames.get(i);
            String fieldValue = paramsForHash.get(fieldName);
            if ((fieldValue != null) && (!fieldValue.isEmpty())) {
                hashData.append(fieldName).append('=').append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8));
                if (i < fieldNames.size() - 1) {
                    hashData.append('&');
                }
            }
        }
        String calculatedHash = hmacSHA512(secretKey, hashData.toString());
        return calculatedHash.equalsIgnoreCase(vnp_SecureHash);
    }

    public static String hmacSHA512(String key, String data) {
        try {
            Mac hmac512 = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            hmac512.init(secretKey);
            StringBuilder hash = new StringBuilder();
            byte[] bytes = hmac512.doFinal(data.getBytes(StandardCharsets.UTF_8));
            for (byte b : bytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hash.append('0');
                }
                hash.append(hex);
            }
            return hash.toString();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
