package com.mindlift.messaging;

import com.mindlift.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class MoodRecordedHandler {

    private static final Logger log = LoggerFactory.getLogger(MoodRecordedHandler.class);

    private final UserRepository userRepository;

    public MoodRecordedHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public void handle(MoodRecordedMessage message) {
        userRepository.findByUsername(message.username()).ifPresent(user -> {
            user.setMood(message.mood());
            userRepository.save(user);
            log.info(
                    "Synced user mood from {} (entryId={}, mood={})",
                    message.source(),
                    message.entryId(),
                    message.mood()
            );
        });
    }
}
