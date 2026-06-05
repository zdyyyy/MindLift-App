package com.mindlift.repository;

import com.mindlift.entity.DiaryEntry;
import com.mindlift.entity.User;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiaryEntryRepository extends JpaRepository<DiaryEntry, Long> {
    Optional<DiaryEntry> findByUserAndEntryDate(User user, LocalDate entryDate);
}
