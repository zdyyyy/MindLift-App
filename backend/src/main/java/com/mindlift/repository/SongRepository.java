package com.mindlift.repository;

import com.mindlift.entity.Genre;
import com.mindlift.entity.Song;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SongRepository extends JpaRepository<Song, Long> {
    List<Song> findByGenre(Genre genre);
}
