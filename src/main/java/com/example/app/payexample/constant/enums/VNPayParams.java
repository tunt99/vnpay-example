package com.example.app.payexample.constant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
public enum VNPayParams {

    /*
    * For details info, refer: https://sandbox.vnpayment.vn/apis/docs/thanh-toan-pay/pay.html
    * */

    // Common params
    VNP_AMOUNT("vnp_Amount"),
    VNP_ORDER_INFO("vnp_OrderInfo"),
    VNP_TMN_CODE("vnp_TmnCode"),
    VNP_TXN_REF("vnp_TxnRef"),
    VNP_SECURE_HASH("vnp_SecureHash"),

    // Params for API pay (Include common params)
    VNP_VERSION("vnp_Version"),
    VNP_COMMAND("vnp_Command"),
    VNP_CURR_CODE("vnp_CurrCode"),
    VNP_IP_ADDR("vnp_IpAddr"),
    VNP_LOCALE("vnp_Locale"),
    VNP_ORDER_TYPE("vnp_OrderType"),
    VNP_RETURN_URL("vnp_ReturnUrl"),
    VNP_EXPIRE_DATE("vnp_ExpireDate"),
    VNP_CREATE_DATE("vnp_CreateDate"),

    // Params for API callback return url (Include common params)
    VNP_BANK_TRAN_NO("vnp_BankTranNo"),
    VNP_BANK_CODE("vnp_BankCode"),
    VNP_CARD_TYPE("vnp_CardType"),
    VNP_PAY_DATE("vnp_PayDate"),
    VNP_RESPONSE_CODE("vnp_ResponseCode"),
    VNP_TRANSACTION_NO("vnp_TransactionNo"),
    VNP_TRANSACTION_STATUS("vnp_TransactionStatus");

    private final String value;
}
