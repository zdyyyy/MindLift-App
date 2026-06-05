package com.mindlift.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.concurrent.TimeUnit;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig {

    public static final String GENRES_CACHE = "genres";
    public static final String SONGS_CACHE = "songs";

    @Bean
    public CacheManager cacheManager(MindliftProperties properties) {
        CaffeineCacheManager manager = new CaffeineCacheManager(GENRES_CACHE, SONGS_CACHE);
        manager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(properties.getCache().getGenresTtlMinutes(), TimeUnit.MINUTES));
        manager.registerCustomCache(
                SONGS_CACHE,
                Caffeine.newBuilder()
                        .maximumSize(1000)
                        .expireAfterWrite(properties.getCache().getSongsTtlMinutes(), TimeUnit.MINUTES)
                        .build()
        );
        return manager;
    }
}
