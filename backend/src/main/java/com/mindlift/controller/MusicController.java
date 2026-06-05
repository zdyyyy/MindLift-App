package com.mindlift.controller;

import com.mindlift.dto.MusicDtos;
import com.mindlift.service.MusicService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/music")
public class MusicController {

    private final MusicService musicService;

    public MusicController(MusicService musicService) {
        this.musicService = musicService;
    }

    @GetMapping("/genres")
    public List<MusicDtos.GenreResponse> genres() {
        return musicService.listGenres();
    }

    @GetMapping("/recommendations")
    public MusicDtos.RecommendationResponse recommendations(@AuthenticationPrincipal UserDetails user) {
        return musicService.getRecommendations(user.getUsername());
    }

    @GetMapping("/genres/{genreId}/songs")
    public List<MusicDtos.SongResponse> songs(@PathVariable Long genreId) {
        return musicService.listSongsByGenre(genreId);
    }

    @GetMapping("/songs/{songId}")
    public MusicDtos.SongResponse song(@PathVariable Long songId) {
        return musicService.getSong(songId);
    }
}
