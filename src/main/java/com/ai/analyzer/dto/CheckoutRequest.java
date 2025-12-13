package com.ai.analyzer.dto;

import lombok.Data;

@Data
public class CheckoutRequest {
    private String successUrl;
    private String cancelUrl;
}

