package com.mindlift.service;

import com.mindlift.dto.PlaceDtos;
import com.mindlift.entity.Review;
import com.mindlift.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Transactional
    public PlaceDtos.ReviewResponse submit(String username, PlaceDtos.ReviewRequest request) {
        Review review = new Review();
        review.setPlaceId(request.placeId());
        review.setPlaceName(request.placeName());
        review.setReviewText(request.reviewText());
        review.setRating(request.rating());
        review.setUsername(username);
        Review saved = reviewRepository.save(review);
        return new PlaceDtos.ReviewResponse(
                saved.getId(),
                saved.getPlaceId(),
                saved.getPlaceName(),
                saved.getUsername(),
                saved.getReviewText(),
                saved.getRating()
        );
    }
}
