package com.autodeals.infrastructure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "autodeals")
public class AutodealsProperties {

    private final Jwt jwt = new Jwt();
    private final Stripe stripe = new Stripe();
    private final Fees fees = new Fees();
    private final Gcp gcp = new Gcp();
    private final Redis redis = new Redis();

    public Jwt getJwt() {
        return jwt;
    }

    public Stripe getStripe() {
        return stripe;
    }

    public Fees getFees() {
        return fees;
    }

    public Gcp getGcp() {
        return gcp;
    }

    public Redis getRedis() {
        return redis;
    }

    public static class Jwt {
        private String secret = "change-me-to-a-very-long-secret-key-at-least-256-bits-for-hs256";
        private long expirationMs = 86_400_000L;
        private long refreshExpirationMs = 604_800_000L;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpirationMs() {
            return expirationMs;
        }

        public void setExpirationMs(long expirationMs) {
            this.expirationMs = expirationMs;
        }

        public long getRefreshExpirationMs() {
            return refreshExpirationMs;
        }

        public void setRefreshExpirationMs(long refreshExpirationMs) {
            this.refreshExpirationMs = refreshExpirationMs;
        }
    }

    public static class Stripe {
        private String apiKey = "sk_test_placeholder";
        private String webhookSecret = "";

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getWebhookSecret() {
            return webhookSecret;
        }

        public void setWebhookSecret(String webhookSecret) {
            this.webhookSecret = webhookSecret;
        }
    }

    public static class Fees {
        private double commissionPercent = 2.5;

        public double getCommissionPercent() {
            return commissionPercent;
        }

        public void setCommissionPercent(double commissionPercent) {
            this.commissionPercent = commissionPercent;
        }
    }

    public static class Gcp {
        private final Pubsub pubsub = new Pubsub();

        public Pubsub getPubsub() {
            return pubsub;
        }

        public static class Pubsub {
            private boolean enabled = false;
            private String topic = "auction-events";

            public boolean isEnabled() {
                return enabled;
            }

            public void setEnabled(boolean enabled) {
                this.enabled = enabled;
            }

            public String getTopic() {
                return topic;
            }

            public void setTopic(String topic) {
                this.topic = topic;
            }
        }
    }

    public static class Redis {
        private boolean enabled = false;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
