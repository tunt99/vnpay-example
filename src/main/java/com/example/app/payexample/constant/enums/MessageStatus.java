package com.example.app.payexample.constant.enums;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public enum MessageStatus {
    SUCCESS("00", "Success"),
    FAIL("01", "Fail"),
    NOT_FOUND("404", "Not found!"),
    BAD_REQUEST("99", "Username is exists"),
    NO_CONTENT("204", "No content"),
    WRONG_PASS("400", "Wrong password"),
    UNAUTHORIZED("401", "Unauthorized");

    private String code;
    private String description;

    MessageStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }


}
