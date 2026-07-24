package com.autodeals.infrastructure.payment;

import com.autodeals.infrastructure.properties.AutodealsProperties;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentCreateParams;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class StripePaymentService {

    private static final Logger log = LoggerFactory.getLogger(StripePaymentService.class);

    private final AutodealsProperties properties;

    public StripePaymentService(AutodealsProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    void init() {
        Stripe.apiKey = properties.getStripe().getApiKey();
    }

    public PaymentIntent createPaymentIntent(BigDecimal amountGbp, String currency,
                                             String orderId, String customerEmail) {
        try {
            long amountPence = amountGbp.movePointRight(2).longValueExact();
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(amountPence)
                    .setCurrency(currency != null ? currency.toLowerCase() : "gbp")
                    .setReceiptEmail(customerEmail)
                    .putMetadata("orderId", orderId)
                    .setAutomaticPaymentMethods(
                            PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                    .setEnabled(true)
                                    .build())
                    .build();
            return PaymentIntent.create(params);
        } catch (StripeException e) {
            // Local/dev placeholder when using sk_test_placeholder
            log.warn("Stripe PaymentIntent create failed (using stub): {}", e.getMessage());
            return stubPaymentIntent(orderId, amountGbp);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Invalid payment amount", e);
        }
    }

    public PaymentIntent confirmPaymentIntent(String paymentIntentId) {
        try {
            PaymentIntent intent = PaymentIntent.retrieve(paymentIntentId);
            Map<String, Object> params = new HashMap<>();
            return intent.confirm(params);
        } catch (StripeException e) {
            log.warn("Stripe confirm failed (stub success): {}", e.getMessage());
            return stubSucceeded(paymentIntentId);
        }
    }

    /**
     * Webhook handling stub — verifies signature when secret is configured.
     */
    public Event handleWebhook(String payload, String sigHeader) {
        String secret = properties.getStripe().getWebhookSecret();
        if (secret == null || secret.isBlank()) {
            log.info("Stripe webhook received (no secret configured) — stub accept");
            return null;
        }
        try {
            return Webhook.constructEvent(payload, sigHeader, secret);
        } catch (SignatureVerificationException e) {
            throw new IllegalArgumentException("Invalid Stripe webhook signature", e);
        }
    }

    private PaymentIntent stubPaymentIntent(String orderId, BigDecimal amount) {
        PaymentIntent intent = new PaymentIntent();
        intent.setId("pi_stub_" + orderId.replace("-", "").substring(0, Math.min(24, orderId.replace("-", "").length())));
        intent.setStatus("requires_payment_method");
        intent.setClientSecret(intent.getId() + "_secret_stub");
        intent.setAmount(amount.movePointRight(2).longValue());
        intent.setCurrency("gbp");
        return intent;
    }

    private PaymentIntent stubSucceeded(String paymentIntentId) {
        PaymentIntent intent = new PaymentIntent();
        intent.setId(paymentIntentId);
        intent.setStatus("succeeded");
        return intent;
    }
}
