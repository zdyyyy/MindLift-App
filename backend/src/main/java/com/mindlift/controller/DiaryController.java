package com.mindlift.controller;

import com.mindlift.dto.DiaryDtos;
import com.mindlift.service.DiaryService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/diary")
public class DiaryController {

    private final DiaryService diaryService;

    public DiaryController(DiaryService diaryService) {
        this.diaryService = diaryService;
    }

    @PostMapping
    public DiaryDtos.MoodResponse append(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody DiaryDtos.DiaryAppendRequest request
    ) {
        return diaryService.appendEntry(user.getUsername(), request);
    }

    @GetMapping
    public DiaryDtos.DiaryEntryResponse getByDate(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return diaryService.getEntry(user.getUsername(), date);
    }
}
