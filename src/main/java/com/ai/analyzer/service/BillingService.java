package com.ai.analyzer.service;

import com.ai.analyzer.model.User;
import com.ai.analyzer.repository.UserRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class BillingService {

    @Autowired
    private UserRepository userRepository;

    @Value("${app.stripe.secret-key}")
    private String stripeSecretKey;

    @Value("${app.stripe.public-key}")
    private String stripePublicKey;

    @Value("${app.stripe.webhook-secret}")
    private String webhookSecret;

    public String createCheckoutSession(String email, String successUrl, String cancelUrl) {
        Stripe.apiKey = stripeSecretKey;

        try {
            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                    .setSuccessUrl(successUrl + "?session_id={CHECKOUT_SESSION_ID}")
                    .setCancelUrl(cancelUrl)
                    .setCustomerEmail(email)
                    .addLineItem(
                            SessionCreateParams.LineItem.builder()
                                    .setPrice("price_pro_monthly") // Replace with your actual Stripe price ID
                                    .setQuantity(1L)
                                    .build())
                    .build();

            Session session = Session.create(params);
            return session.getId();
        } catch (StripeException e) {
            throw new RuntimeException("Failed to create checkout session: " + e.getMessage(), e);
        }
    }

    public void handleCheckoutSuccess(String sessionId) {
        Stripe.apiKey = stripeSecretKey;

        try {
            Session session = Session.retrieve(sessionId);
            String email = session.getCustomerEmail();

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            user.setPlan(User.Plan.PRO);
            userRepository.save(user);
        } catch (StripeException e) {
            throw new RuntimeException("Failed to process checkout: " + e.getMessage(), e);
        }
    }
}

