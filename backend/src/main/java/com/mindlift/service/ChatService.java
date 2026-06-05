package com.mindlift.service;

import com.mindlift.dto.ChatDtos;
import com.mindlift.entity.ChatMessage;
import com.mindlift.entity.MoodEntry;
import com.mindlift.entity.User;
import com.mindlift.exception.ApiException;
import com.mindlift.repository.ChatMessageRepository;
import com.mindlift.repository.UserRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatService {

    private static final String SYSTEM_PROMPT = """
            You are MindLift, a warm and concise mental wellness companion.
            Offer empathy, practical coping ideas, and gentle encouragement.
            Keep replies under 120 words unless the user asks for more.
            You are not a licensed therapist. If the user mentions self-harm, suicide, or danger,
            urge them to contact local emergency services or a crisis hotline immediately.
            Do not diagnose medical conditions.
            """;

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final OpenAiClient openAiClient;
    private final MoodHistoryService moodHistoryService;
    private final MoodService moodService;

    public ChatService(
            ChatMessageRepository chatMessageRepository,
            UserRepository userRepository,
            OpenAiClient openAiClient,
            MoodHistoryService moodHistoryService,
            MoodService moodService
    ) {
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
        this.openAiClient = openAiClient;
        this.moodHistoryService = moodHistoryService;
        this.moodService = moodService;
    }

    @Transactional
    public ChatDtos.SendResponse send(String username, ChatDtos.SendRequest request) throws Exception {
        User user = requireUser(username);

        ChatMessage userMsg = new ChatMessage();
        userMsg.setUser(user);
        userMsg.setRole(ChatMessage.Role.USER);
        userMsg.setContent(request.message().trim());
        chatMessageRepository.save(userMsg);

        String reply;
        if (openAiClient.isConfigured()) {
            reply = openAiClient.chatCompletion(buildPrompt(user));
        } else {
            reply = fallbackReply(request.message().trim());
        }

        ChatMessage assistantMsg = new ChatMessage();
        assistantMsg.setUser(user);
        assistantMsg.setRole(ChatMessage.Role.ASSISTANT);
        assistantMsg.setContent(reply);
        chatMessageRepository.save(assistantMsg);

        String detectedMood = moodService.predictMood(request.message().trim());
        moodHistoryService.record(username, detectedMood, MoodEntry.Source.CHAT);

        return new ChatDtos.SendResponse(reply, loadRecent(username));
    }

    public ChatDtos.HistoryResponse history(String username) {
        return new ChatDtos.HistoryResponse(loadRecent(username));
    }

    private List<ChatDtos.MessageItem> loadRecent(String username) {
        User user = requireUser(username);
        List<ChatMessage> messages = new ArrayList<>(
                chatMessageRepository.findByUserOrderByCreatedAtDesc(user, PageRequest.of(0, 50))
        );
        Collections.reverse(messages);
        return messages.stream()
                .map(m -> new ChatDtos.MessageItem(
                        m.getRole().name().toLowerCase(),
                        m.getContent(),
                        m.getCreatedAt()
                ))
                .toList();
    }

    private List<Map<String, String>> buildPrompt(User user) {
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", SYSTEM_PROMPT));

        if (user.getMood() != null && !user.getMood().isBlank()) {
            messages.add(Map.of(
                    "role", "system",
                    "content", "The user's latest detected mood is: " + user.getMood()
            ));
        }

        List<ChatMessage> history = new ArrayList<>(
                chatMessageRepository.findByUserOrderByCreatedAtDesc(user, PageRequest.of(0, 20))
        );
        Collections.reverse(history);

        for (ChatMessage msg : history) {
            messages.add(Map.of(
                    "role", msg.getRole() == ChatMessage.Role.USER ? "user" : "assistant",
                    "content", msg.getContent()
            ));
        }
        return messages;
    }

    private String fallbackReply(String message) {
        String lower = message.toLowerCase();
        if (lower.contains("sad") || lower.contains("lonely") || lower.contains("难过")) {
            return "I hear that you're going through a heavy time. It might help to write a short diary entry "
                    + "and listen to something calming from your recommended music.";
        }
        if (lower.contains("anxious") || lower.contains("worried") || lower.contains("焦虑")) {
            return "Anxiety can feel overwhelming. Try a few slow breaths, then note what is on your mind in your diary.";
        }
        return "Thank you for sharing. I'm here with you. Consider journaling today and checking your mood trends "
                + "to notice what helps you feel better.";
    }

    private User requireUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
