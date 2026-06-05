package com.mindlift.messaging;

import com.mindlift.config.MindliftProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class MoodEventPublisher {

    private final MindliftProperties properties;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final MoodRecordedHandler moodRecordedHandler;

    public MoodEventPublisher(
            MindliftProperties properties,
            ApplicationEventPublisher applicationEventPublisher,
            MoodRecordedHandler moodRecordedHandler
    ) {
        this.properties = properties;
        this.applicationEventPublisher = applicationEventPublisher;
        this.moodRecordedHandler = moodRecordedHandler;
    }

    public void publishAfterSave(MoodRecordedMessage message) {
        if (properties.getRabbitmq().isEnabled()) {
            applicationEventPublisher.publishEvent(new MoodRecordedOutboundEvent(message));
        } else {
            moodRecordedHandler.handle(message);
        }
    }
}
