package com.mindlift.service;

import com.mindlift.dto.DiaryDtos;
import com.mindlift.entity.DiaryEntry;
import com.mindlift.entity.MoodEntry;
import com.mindlift.entity.User;
import com.mindlift.exception.ApiException;
import com.mindlift.repository.DiaryEntryRepository;
import com.mindlift.repository.UserRepository;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DiaryService {

    private final DiaryEntryRepository diaryEntryRepository;
    private final UserRepository userRepository;
    private final MoodService moodService;
    private final MoodHistoryService moodHistoryService;

    public DiaryService(
            DiaryEntryRepository diaryEntryRepository,
            UserRepository userRepository,
            MoodService moodService,
            MoodHistoryService moodHistoryService
    ) {
        this.diaryEntryRepository = diaryEntryRepository;
        this.userRepository = userRepository;
        this.moodService = moodService;
        this.moodHistoryService = moodHistoryService;
    }

    @Transactional
    public DiaryDtos.MoodResponse appendEntry(String username, DiaryDtos.DiaryAppendRequest request) {
        User user = requireUser(username);
        LocalDate today = LocalDate.now();
        DiaryEntry entry = diaryEntryRepository.findByUserAndEntryDate(user, today)
                .orElseGet(() -> {
                    DiaryEntry created = new DiaryEntry();
                    created.setUser(user);
                    created.setEntryDate(today);
                    created.setContent("");
                    return created;
                });

        String updated = entry.getContent().isBlank()
                ? request.text()
                : entry.getContent() + "\n" + request.text();
        entry.setContent(updated);
        diaryEntryRepository.save(entry);

        String mood = moodService.predictMood(request.text());
        moodHistoryService.record(username, mood, MoodEntry.Source.DIARY);

        return new DiaryDtos.MoodResponse(mood);
    }

    public DiaryDtos.DiaryEntryResponse getEntry(String username, LocalDate date) {
        User user = requireUser(username);
        return diaryEntryRepository.findByUserAndEntryDate(user, date)
                .map(e -> new DiaryDtos.DiaryEntryResponse(date, e.getContent()))
                .orElse(new DiaryDtos.DiaryEntryResponse(date, "No diary notes on " + date));
    }

    private User requireUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
