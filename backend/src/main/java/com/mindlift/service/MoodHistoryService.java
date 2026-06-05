package com.mindlift.service;

import com.mindlift.entity.MoodEntry;
import com.mindlift.entity.User;
import com.mindlift.messaging.MoodEventPublisher;
import com.mindlift.messaging.MoodRecordedMessage;
import com.mindlift.repository.MoodEntryRepository;
import com.mindlift.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MoodHistoryService {

    private final MoodEntryRepository moodEntryRepository;
    private final UserRepository userRepository;
    private final MoodEventPublisher moodEventPublisher;

    public MoodHistoryService(
            MoodEntryRepository moodEntryRepository,
            UserRepository userRepository,
            MoodEventPublisher moodEventPublisher
    ) {
        this.moodEntryRepository = moodEntryRepository;
        this.userRepository = userRepository;
        this.moodEventPublisher = moodEventPublisher;
    }

    @Transactional
    public void record(String username, String mood, MoodEntry.Source source) {
        User user = userRepository.findByUsername(username).orElseThrow();
        MoodEntry entry = new MoodEntry();
        entry.setUser(user);
        entry.setMood(mood);
        entry.setSource(source);
        moodEntryRepository.save(entry);

        moodEventPublisher.publishAfterSave(new MoodRecordedMessage(
                entry.getId(),
                username,
                mood,
                source.name(),
                entry.getRecordedAt()
        ));
    }
}
