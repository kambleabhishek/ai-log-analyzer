package com.ai.analyzer.controller;

import com.ai.analyzer.dto.CheckoutRequest;
import com.ai.analyzer.dto.CheckoutResponse;
import com.ai.analyzer.service.AuthService;
import com.ai.analyzer.service.BillingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/billing")
@CrossOrigin(origins = "*")
public class BillingController {

    @Autowired
    private BillingService billingService;

    @Autowired
    private AuthService authService;

    @Value("${app.stripe.public-key}")
    private String stripePublicKey;

    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponse> createCheckout(
            @RequestBody CheckoutRequest request,
            Authentication authentication) {
        String email = ((UserDetails) authentication.getPrincipal()).getUsername();

        String sessionId = billingService.createCheckoutSession(
                email, request.getSuccessUrl(), request.getCancelUrl());

        return ResponseEntity.ok(CheckoutResponse.builder()
                .sessionId(sessionId)
                .url("https://checkout.stripe.com/pay/" + sessionId)
                .build());
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(@RequestBody String payload, @RequestHeader("Stripe-Signature") String sigHeader) {
        // In production, verify webhook signature
        // For now, handle checkout success
        billingService.handleCheckoutSuccess(extractSessionId(payload));
        return ResponseEntity.ok("OK");
    }

    private String extractSessionId(String payload) {
        // Simplified - in production use Stripe webhook verification
        // This is a placeholder
        return "session_id";
    }
}

