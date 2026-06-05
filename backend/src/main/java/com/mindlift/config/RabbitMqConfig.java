package com.mindlift.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "mindlift.rabbitmq", name = "enabled", havingValue = "true", matchIfMissing = true)
public class RabbitMqConfig {

    @Bean
    public MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public TopicExchange mindliftExchange(MindliftProperties properties) {
        return new TopicExchange(properties.getRabbitmq().getExchange(), true, false);
    }

    @Bean
    public Queue moodRecordedQueue(MindliftProperties properties) {
        return new Queue(properties.getRabbitmq().getMoodRecordedQueue(), true);
    }

    @Bean
    public Binding moodRecordedBinding(
            Queue moodRecordedQueue,
            TopicExchange mindliftExchange,
            MindliftProperties properties
    ) {
        return BindingBuilder.bind(moodRecordedQueue)
                .to(mindliftExchange)
                .with(properties.getRabbitmq().getMoodRecordedRoutingKey());
    }
}
