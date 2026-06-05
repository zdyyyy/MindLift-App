package com.mindlift.controller;

import com.mindlift.dto.MoodTrendDtos;
import com.mindlift.service.MoodTrendService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mood")
public class MoodController {

    private final MoodTrendService moodTrendService;

    public MoodController(MoodTrendService moodTrendService) {
        this.moodTrendService = moodTrendService;
    }

    @GetMapping("/trend")
    public MoodTrendDtos.TrendResponse trend(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(defaultValue = "30") int days
    ) {
        return moodTrendService.getTrend(user.getUsername(), Math.min(days, 90));
    }

    @GetMapping("/predict")
    public MoodTrendDtos.PredictResponse predict(@AuthenticationPrincipal UserDetails user) {
        return moodTrendService.predict(user.getUsername());
    }
}
