package com.mindlift.scheduler;

import com.mindlift.config.CacheConfig;
import com.mindlift.config.MindliftProperties;
import com.mindlift.repository.MoodEntryRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(prefix = "mindlift.scheduler", name = "enabled", havingValue = "true", matchIfMissing = true)
public class MoodMaintenanceScheduler {

    private static final Logger log = LoggerFactory.getLogger(MoodMaintenanceScheduler.class);

    private final MoodEntryRepository moodEntryRepository;
    private final MindliftProperties properties;

    public MoodMaintenanceScheduler(MoodEntryRepository moodEntryRepository, MindliftProperties properties) {
        this.moodEntryRepository = moodEntryRepository;
        this.properties = properties;
    }

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void purgeOldMoodEntries() {
        int retentionDays = properties.getScheduler().getMoodRetentionDays();
        Instant cutoff = Instant.now().minus(retentionDays, ChronoUnit.DAYS);
        long removed = moodEntryRepository.deleteByRecordedAtBefore(cutoff);
        if (removed > 0) {
            log.info("Purged {} mood entries older than {} days", removed, retentionDays);
        }
    }

    @Scheduled(cron = "0 0 * * * *")
    @CacheEvict(value = {CacheConfig.GENRES_CACHE, CacheConfig.SONGS_CACHE}, allEntries = true)
    public void evictMusicCaches() {
        log.debug("Music caches evicted by scheduler");
    }
}
