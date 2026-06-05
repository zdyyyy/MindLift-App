package com.mindlift.controller;

import com.mindlift.dto.PlaceDtos;
import com.mindlift.service.PlacesService;
import com.mindlift.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/places")
public class PlacesController {

    private final PlacesService placesService;
    private final ReviewService reviewService;

    public PlacesController(PlacesService placesService, ReviewService reviewService) {
        this.placesService = placesService;
        this.reviewService = reviewService;
    }

    @GetMapping("/nearby")
    public List<PlaceDtos.PlaceResponse> nearby(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "5000") int radius
    ) {
        return placesService.searchNearbyGyms(lat, lng, radius);
    }

    @PostMapping("/reviews")
    public PlaceDtos.ReviewResponse submitReview(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody PlaceDtos.ReviewRequest request
    ) {
        return reviewService.submit(user.getUsername(), request);
    }
}
