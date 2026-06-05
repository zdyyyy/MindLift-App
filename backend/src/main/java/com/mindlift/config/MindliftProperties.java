package com.mindlift.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mindlift")
public class MindliftProperties {

    private final Jwt jwt = new Jwt();
    private final OpenAi openai = new OpenAi();
    private final Google google = new Google();
    private final Cache cache = new Cache();
    private final Scheduler scheduler = new Scheduler();
    private final DemoFeatures demoFeatures = new DemoFeatures();
    private final Rabbitmq rabbitmq = new Rabbitmq();

    public Jwt getJwt() {
        return jwt;
    }

    public OpenAi getOpenai() {
        return openai;
    }

    public Google getGoogle() {
        return google;
    }

    public Cache getCache() {
        return cache;
    }

    public Scheduler getScheduler() {
        return scheduler;
    }

    public DemoFeatures getDemoFeatures() {
        return demoFeatures;
    }

    public Rabbitmq getRabbitmq() {
        return rabbitmq;
    }

    public static class Jwt {
        private String secret;
        private long expirationMs = 86400000L;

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
    }

    public static class OpenAi {
        private String apiKey = "";
        private String baseUrl = "https://api.openai.com/v1";

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }

    public static class Google {
        private String mapsApiKey = "";

        public String getMapsApiKey() {
            return mapsApiKey;
        }

        public void setMapsApiKey(String mapsApiKey) {
            this.mapsApiKey = mapsApiKey;
        }
    }

    public static class Cache {
        private int genresTtlMinutes = 30;
        private int songsTtlMinutes = 15;

        public int getGenresTtlMinutes() {
            return genresTtlMinutes;
        }

        public void setGenresTtlMinutes(int genresTtlMinutes) {
            this.genresTtlMinutes = genresTtlMinutes;
        }

        public int getSongsTtlMinutes() {
            return songsTtlMinutes;
        }

        public void setSongsTtlMinutes(int songsTtlMinutes) {
            this.songsTtlMinutes = songsTtlMinutes;
        }
    }

    public static class Scheduler {
        private boolean enabled = true;
        private int moodRetentionDays = 365;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getMoodRetentionDays() {
            return moodRetentionDays;
        }

        public void setMoodRetentionDays(int moodRetentionDays) {
            this.moodRetentionDays = moodRetentionDays;
        }
    }

    public static class DemoFeatures {
        private boolean enabled;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    public static class Rabbitmq {
        private boolean enabled = true;
        private String exchange = "mindlift.events";
        private String moodRecordedQueue = "mindlift.mood.recorded";
        private String moodRecordedRoutingKey = "mood.recorded";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getExchange() {
            return exchange;
        }

        public void setExchange(String exchange) {
            this.exchange = exchange;
        }

        public String getMoodRecordedQueue() {
            return moodRecordedQueue;
        }

        public void setMoodRecordedQueue(String moodRecordedQueue) {
            this.moodRecordedQueue = moodRecordedQueue;
        }

        public String getMoodRecordedRoutingKey() {
            return moodRecordedRoutingKey;
        }

        public void setMoodRecordedRoutingKey(String moodRecordedRoutingKey) {
            this.moodRecordedRoutingKey = moodRecordedRoutingKey;
        }
    }
}
