package com.mindlift.messaging;

import com.mindlift.config.MindliftProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@ConditionalOnProperty(prefix = "mindlift.rabbitmq", name = "enabled", havingValue = "true", matchIfMissing = true)
public class MoodRabbitBridge {

    private final RabbitTemplate rabbitTemplate;
    private final MindliftProperties properties;

    public MoodRabbitBridge(RabbitTemplate rabbitTemplate, MindliftProperties properties) {
        this.rabbitTemplate = rabbitTemplate;
        this.properties = properties;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendToRabbit(MoodRecordedOutboundEvent event) {
        MindliftProperties.Rabbitmq rabbit = properties.getRabbitmq();
        rabbitTemplate.convertAndSend(
                rabbit.getExchange(),
                rabbit.getMoodRecordedRoutingKey(),
                event.message()
        );
    }
}
