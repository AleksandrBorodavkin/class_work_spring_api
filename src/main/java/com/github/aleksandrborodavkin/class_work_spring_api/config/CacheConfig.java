package com.github.aleksandrborodavkin.class_work_spring_api.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager("weather", "randomUsers", "countries", "crypto");
        cacheManager.setCaffeine(caffeineCacheBuilder());
        return cacheManager;
    }

    Caffeine<Object, Object> caffeineCacheBuilder() {
        return Caffeine.newBuilder()
                .initialCapacity(100) // Начальный размер хэш-таблицы  
                .maximumSize(500) // Максимум 500 записей
                .expireAfterWrite(10, TimeUnit.MINUTES) // Удалять через 10 минут после записи
                .expireAfterAccess(30, TimeUnit.MINUTES) // Удалять через 30 минут после последнего доступа
                .recordStats(); // Явно включаем сбор статистики
    }
}
