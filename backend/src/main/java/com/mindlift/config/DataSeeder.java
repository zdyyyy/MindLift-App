package com.mindlift.config;

import com.mindlift.entity.Genre;
import com.mindlift.entity.Song;
import com.mindlift.entity.User;
import com.mindlift.repository.GenreRepository;
import com.mindlift.repository.SongRepository;
import com.mindlift.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(
            GenreRepository genreRepository,
            SongRepository songRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (genreRepository.count() > 0) {
                return;
            }

            if (!userRepository.existsByUsername("demo")) {
                User demo = new User();
                demo.setUsername("demo");
                demo.setPassword(passwordEncoder.encode("demo123"));
                demo.setFirstName("Demo");
                demo.setLastName("User");
                demo.setEmail("demo@mindlift.app");
                userRepository.save(demo);
            }

            Genre classical = saveGenre(genreRepository, "Classical", "https://picsum.photos/seed/classical/400");
            Genre electronic = saveGenre(genreRepository, "Electronic", "https://picsum.photos/seed/electronic/400");
            Genre country = saveGenre(genreRepository, "Country", "https://picsum.photos/seed/country/400");
            Genre hipHop = saveGenre(genreRepository, "Hip Hop", "https://picsum.photos/seed/hiphop/400");

            saveSong(songRepository, classical, "Calm Waters", "MindLift Ensemble",
                    "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                    "https://picsum.photos/seed/song1/300");
            saveSong(songRepository, classical, "Gentle Dawn", "Serenity Strings",
                    "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                    "https://picsum.photos/seed/song2/300");
            saveSong(songRepository, electronic, "Neon Pulse", "Echo Grid",
                    "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
                    "https://picsum.photos/seed/song3/300");
            saveSong(songRepository, country, "Open Road", "Willow Creek",
                    "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
                    "https://picsum.photos/seed/song4/300");
            saveSong(songRepository, hipHop, "Steady Flow", "Urban Calm",
                    "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
                    "https://picsum.photos/seed/song5/300");
        };
    }

    private static Genre saveGenre(GenreRepository repo, String name, String coverUrl) {
        Genre genre = new Genre();
        genre.setName(name);
        genre.setCoverUrl(coverUrl);
        return repo.save(genre);
    }

    private static void saveSong(
            SongRepository repo,
            Genre genre,
            String title,
            String artist,
            String url,
            String coverUrl
    ) {
        Song song = new Song();
        song.setGenre(genre);
        song.setTitle(title);
        song.setArtist(artist);
        song.setUrl(url);
        song.setCoverUrl(coverUrl);
        repo.save(song);
    }
}
