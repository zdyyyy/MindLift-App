package com.mindlift.repository;

import com.mindlift.entity.MoodEntry;
import com.mindlift.entity.User;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MoodEntryRepository extends JpaRepository<MoodEntry, Long> {

    List<MoodEntry> findByUserAndRecordedAtAfterOrderByRecordedAtAsc(User user, Instant since);

    List<MoodEntry> findByUserOrderByRecordedAtDesc(User user);

    long deleteByRecordedAtBefore(Instant cutoff);
}
