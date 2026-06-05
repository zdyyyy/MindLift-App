package com.mindlift.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mindlift.entity.User;
import com.mindlift.repository.UserRepository;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@Import(MoodRecordedHandler.class)
@ActiveProfiles("test")
class MoodRecordedHandlerTest {

    @Autowired
    private MoodRecordedHandler handler;

    @Autowired
    private UserRepository userRepository;

    @Test
    void updatesUserMood() {
        User user = new User();
        user.setUsername("rabbit-test");
        user.setPassword("encoded");
        userRepository.save(user);

        handler.handle(new MoodRecordedMessage(
                1L,
                "rabbit-test",
                "happy",
                "DIARY",
                Instant.now()
        ));

        User updated = userRepository.findByUsername("rabbit-test").orElseThrow();
        assertEquals("happy", updated.getMood());
    }
}
