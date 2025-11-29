package com.example.app.payexample.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Setter
@Getter
@Configuration
@ConfigurationProperties(prefix = "vnpay.properties")
public class VNPayProperties {

    private String hashSecret;
    private String tmnCode;
    private String returnUrl;
    private String paymentUrl;
}
