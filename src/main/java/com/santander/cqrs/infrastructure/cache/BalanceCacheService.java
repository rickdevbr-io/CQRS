package com.santander.cqrs.infrastructure.cache;

import com.santander.cqrs.application.dto.query.BalanceQueryResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
public class BalanceCacheService {

    private static final String BALANCE_CACHE_KEY_PREFIX = "balance:user:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(30);

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public void cacheBalance(Long userId, BalanceQueryResult balance) {
        try {
            String key = BALANCE_CACHE_KEY_PREFIX + userId;
            String value = objectMapper.writeValueAsString(balance);
            redisTemplate.opsForValue().set(key, value, CACHE_TTL);
        } catch (JsonProcessingException e) {
            System.err.println("Erro ao serializar balance para cache: " + e.getMessage());
        }
    }

    public Optional<BalanceQueryResult> getCachedBalance(Long userId) {
        try {
            String key = BALANCE_CACHE_KEY_PREFIX + userId;
            String value = redisTemplate.opsForValue().get(key);
            
            if (value != null) {
                BalanceQueryResult balance = objectMapper.readValue(value, BalanceQueryResult.class);
                return Optional.of(balance);
            }
        } catch (JsonProcessingException e) {
            System.err.println("Erro ao deserializar balance do cache: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    public void invalidateBalance(Long userId) {
        String key = BALANCE_CACHE_KEY_PREFIX + userId;
        redisTemplate.delete(key);
    }
}
