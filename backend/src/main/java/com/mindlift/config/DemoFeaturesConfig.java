package com.mindlift.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoFeaturesConfig {

    private static final Logger log = LoggerFactory.getLogger(DemoFeaturesConfig.class);

    @Bean
    @ConditionalOnProperty(prefix = "mindlift.demo-features", name = "enabled", havingValue = "true")
    public DemoFeatureMarker demoFeatureMarker() {
        log.info("Demo features enabled (@ConditionalOnProperty)");
        return new DemoFeatureMarker();
    }

    public static final class DemoFeatureMarker {
    }
}
