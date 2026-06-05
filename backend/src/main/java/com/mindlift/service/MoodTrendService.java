package com.mindlift.service;

import com.mindlift.dto.MoodTrendDtos;
import com.mindlift.entity.MoodEntry;
import com.mindlift.entity.User;
import com.mindlift.exception.ApiException;
import com.mindlift.repository.MoodEntryRepository;
import com.mindlift.repository.UserRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class MoodTrendService {

    private static final Set<String> VALID_MOODS = Set.of("happy", "sad", "fear", "angry");
    private static final Pattern MOOD_PATTERN = Pattern.compile("\\b(happy|sad|fear|angry)\\b");

    private final MoodEntryRepository moodEntryRepository;
    private final UserRepository userRepository;
    private final OpenAiClient openAiClient;

    public MoodTrendService(
            MoodEntryRepository moodEntryRepository,
            UserRepository userRepository,
            OpenAiClient openAiClient
    ) {
        this.moodEntryRepository = moodEntryRepository;
        this.userRepository = userRepository;
        this.openAiClient = openAiClient;
    }

    public MoodTrendDtos.TrendResponse getTrend(String username, int days) {
        User user = requireUser(username);
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);
        List<MoodEntry> entries = moodEntryRepository.findByUserAndRecordedAtAfterOrderByRecordedAtAsc(user, since);

        List<MoodTrendDtos.MoodPoint> points = entries.stream()
                .map(e -> new MoodTrendDtos.MoodPoint(
                        e.getRecordedAt(),
                        e.getMood(),
                        e.getSource().name()
                ))
                .toList();

        Map<String, Long> counts = entries.stream()
                .collect(Collectors.groupingBy(MoodEntry::getMood, Collectors.counting()));

        return new MoodTrendDtos.TrendResponse(points, counts, user.getMood());
    }

    public MoodTrendDtos.PredictResponse predict(String username) {
        User user = requireUser(username);
        List<MoodEntry> recent = moodEntryRepository.findByUserOrderByRecordedAtDesc(user).stream()
                .limit(30)
                .sorted(Comparator.comparing(MoodEntry::getRecordedAt))
                .toList();

        if (recent.isEmpty()) {
            return new MoodTrendDtos.PredictResponse(
                    "happy",
                    "Write a few diary entries first so we can learn your mood patterns.",
                    false
            );
        }

        if (openAiClient.isConfigured()) {
            try {
                return predictWithAi(recent);
            } catch (Exception ignored) {
                // fall through
            }
        }

        return predictWithHeuristic(recent);
    }

    private MoodTrendDtos.PredictResponse predictWithAi(List<MoodEntry> recent) {
        String timeline = recent.stream()
                .map(e -> e.getRecordedAt().toString().substring(0, 10) + ":" + e.getMood())
                .collect(Collectors.joining(", "));

        String raw = openAiClient.chatCompletion(List.of(
                Map.of("role", "system", "content",
                        "You analyze mood timelines for a wellness app. "
                                + "Reply in two lines. Line 1: exactly one mood word (happy, sad, fear, or angry) "
                                + "predicting the user's likely mood tomorrow. "
                                + "Line 2: one short supportive sentence (max 20 words)."),
                Map.of("role", "user", "content", "Mood history (oldest to newest): " + timeline)
        ));

        String[] lines = raw.split("\\R", 2);
        String mood = parseMood(lines.length > 0 ? lines[0] : raw);
        if (mood == null) {
            mood = predictWithHeuristic(recent).predictedMood();
        }
        String insight = lines.length > 1 ? lines[1].trim() : "Based on your recent entries, keep taking small mindful steps.";
        return new MoodTrendDtos.PredictResponse(mood, insight, true);
    }

    private MoodTrendDtos.PredictResponse predictWithHeuristic(List<MoodEntry> recent) {
        Map<String, Long> weights = new LinkedHashMap<>();
        List<MoodEntry> reversed = new ArrayList<>(recent);
        int size = reversed.size();
        for (int i = 0; i < size; i++) {
            String mood = reversed.get(i).getMood();
            long weight = i + 1L;
            weights.merge(mood, weight, Long::sum);
        }

        String predicted = weights.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("happy");

        long happy = weights.getOrDefault("happy", 0L);
        long sad = weights.getOrDefault("sad", 0L);
        long fear = weights.getOrDefault("fear", 0L);
        long angry = weights.getOrDefault("angry", 0L);

        String insight;
        if (sad + fear > happy + angry) {
            insight = "Recent entries lean reflective or heavy. Consider calm music and a short diary tonight.";
        } else if (angry > happy) {
            insight = "Tension showed up recently. A walk or breathing break may help before tomorrow.";
        } else {
            insight = "Your recent pattern looks relatively steady. Keep your journaling rhythm going.";
        }

        return new MoodTrendDtos.PredictResponse(predicted, insight, false);
    }

    private String parseMood(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        Matcher matcher = MOOD_PATTERN.matcher(raw.toLowerCase(Locale.ROOT));
        if (matcher.find()) {
            return matcher.group(1);
        }
        return VALID_MOODS.contains(raw.trim().toLowerCase(Locale.ROOT))
                ? raw.trim().toLowerCase(Locale.ROOT)
                : null;
    }

    private User requireUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
