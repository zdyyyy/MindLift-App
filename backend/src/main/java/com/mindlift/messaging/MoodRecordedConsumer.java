package com.mindlift.messaging;

import com.mindlift.config.MindliftProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "mindlift.rabbitmq", name = "enabled", havingValue = "true", matchIfMissing = true)
public class MoodRecordedConsumer {

    private final MoodRecordedHandler moodRecordedHandler;

    public MoodRecordedConsumer(MoodRecordedHandler moodRecordedHandler) {
        this.moodRecordedHandler = moodRecordedHandler;
    }

    @RabbitListener(queues = "${mindlift.rabbitmq.mood-recorded-queue}")
    public void onMoodRecorded(MoodRecordedMessage message) {
        moodRecordedHandler.handle(message);
    }
}
