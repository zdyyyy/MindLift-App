package com.mindlift.service;

import com.mindlift.dto.MusicDtos;
import com.mindlift.entity.Genre;
import com.mindlift.entity.Song;
import com.mindlift.exception.ApiException;
import com.mindlift.entity.User;
import com.mindlift.repository.GenreRepository;
import com.mindlift.repository.SongRepository;
import com.mindlift.repository.UserRepository;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import com.mindlift.config.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class MusicService {

    private static final Map<String, List<String>> MOOD_TO_GENRE_NAMES = Map.of(
            "happy", List.of("Classical"),
            "sad", List.of("Hip Hop"),
            "fear", List.of("Country"),
            "angry", List.of("Electronic")
    );

    private final GenreRepository genreRepository;
    private final SongRepository songRepository;
    private final UserRepository userRepository;

    public MusicService(
            GenreRepository genreRepository,
            SongRepository songRepository,
            UserRepository userRepository
    ) {
        this.genreRepository = genreRepository;
        this.songRepository = songRepository;
        this.userRepository = userRepository;
    }

    @Cacheable(CacheConfig.GENRES_CACHE)
    public List<MusicDtos.GenreResponse> listGenres() {
        return genreRepository.findAll().stream()
                .map(g -> new MusicDtos.GenreResponse(g.getId(), g.getName(), g.getCoverUrl()))
                .toList();
    }

    public List<MusicDtos.SongResponse> listSongsByGenre(Long genreId) {
        Genre genre = genreRepository.findById(genreId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Genre not found"));
        return songRepository.findByGenre(genre).stream()
                .map(this::toSongResponse)
                .toList();
    }

    @Cacheable(value = CacheConfig.SONGS_CACHE, key = "#songId")
    public MusicDtos.SongResponse getSong(Long songId) {
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Song not found"));
        return toSongResponse(song);
    }

    public MusicDtos.RecommendationResponse getRecommendations(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        String mood = user.getMood();
        if (mood == null || mood.isBlank()) {
            return new MusicDtos.RecommendationResponse(null, List.of());
        }
        String normalizedMood = mood.trim().toLowerCase(Locale.ROOT);
        List<String> genreNames = MOOD_TO_GENRE_NAMES.getOrDefault(normalizedMood, List.of());
        Set<String> nameSet = Set.copyOf(genreNames);
        List<MusicDtos.GenreResponse> recommended = genreRepository.findAll().stream()
                .filter(g -> nameSet.contains(g.getName()))
                .map(g -> new MusicDtos.GenreResponse(g.getId(), g.getName(), g.getCoverUrl()))
                .toList();
        return new MusicDtos.RecommendationResponse(normalizedMood, recommended);
    }

    private MusicDtos.SongResponse toSongResponse(Song song) {
        return new MusicDtos.SongResponse(
                song.getId(),
                song.getTitle(),
                song.getArtist(),
                song.getGenre().getId(),
                song.getUrl(),
                song.getCoverUrl()
        );
    }
}
