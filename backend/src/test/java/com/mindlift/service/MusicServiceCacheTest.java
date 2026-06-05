package com.mindlift.service;

import static org.junit.jupiter.api.Assertions.assertSame;

import com.mindlift.dto.MusicDtos;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class MusicServiceCacheTest {

    @Autowired
    private MusicService musicService;

    @Test
    void listGenresUsesCache() {
        List<MusicDtos.GenreResponse> first = musicService.listGenres();
        List<MusicDtos.GenreResponse> second = musicService.listGenres();
        assertSame(first, second);
    }
}
