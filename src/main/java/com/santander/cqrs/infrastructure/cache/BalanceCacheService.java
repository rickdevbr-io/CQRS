package com.santander.cqrs.infrastructure.cache;

import com.santander.cqrs.application.dto.query.BalanceQueryResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BalanceCacheService {

    private static final int CACHE_TTL_MINUTES = 30;
    
    private final Map<Long, CacheEntry> cache = new ConcurrentHashMap<>();

    public void cacheBalance(Long userId, BalanceQueryResult balance) {
        try {
            LocalDateTime expiration = LocalDateTime.now().plusMinutes(CACHE_TTL_MINUTES);
            cache.put(userId, new CacheEntry(balance, expiration));
        } catch (Exception e) {
            System.err.println("Erro ao armazenar balance no cache: " + e.getMessage());
        }
    }

    public Optional<BalanceQueryResult> getCachedBalance(Long userId) {
        try {
            CacheEntry entry = cache.get(userId);
            
            if (entry != null && entry.expiration.isAfter(LocalDateTime.now())) {
                return Optional.of(entry.balance);
            } else if (entry != null) {
                // Remove entrada expirada
                cache.remove(userId);
            }
        } catch (Exception e) {
            System.err.println("Erro ao recuperar balance do cache: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    public void invalidateBalance(Long userId) {
        cache.remove(userId);
    }
    
    private static class CacheEntry {
        final BalanceQueryResult balance;
        final LocalDateTime expiration;
        
        CacheEntry(BalanceQueryResult balance, LocalDateTime expiration) {
            this.balance = balance;
            this.expiration = expiration;
        }
    }
}
