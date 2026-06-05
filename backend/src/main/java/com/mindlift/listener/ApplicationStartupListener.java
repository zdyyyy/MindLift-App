package com.mindlift.listener;

import com.mindlift.config.MindliftProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class ApplicationStartupListener {

    private static final Logger log = LoggerFactory.getLogger(ApplicationStartupListener.class);

    private final Environment environment;
    private final MindliftProperties properties;

    public ApplicationStartupListener(Environment environment, MindliftProperties properties) {
        this.environment = environment;
        this.properties = properties;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onReady(ApplicationReadyEvent event) {
        String[] profiles = environment.getActiveProfiles();
        String profileLabel = profiles.length == 0 ? "default" : String.join(",", profiles);
        log.info(
                "MindLift ready (profile={}, openai={}, maps={})",
                profileLabel,
                properties.getOpenai().getApiKey().isBlank() ? "off" : "on",
                properties.getGoogle().getMapsApiKey().isBlank() ? "off" : "on"
        );
    }
}
