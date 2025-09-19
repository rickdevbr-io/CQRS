package com.santander.cqrs.infrastructure.repository;

import com.santander.cqrs.domain.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    Optional<Account> findByUserId(Long userId);
    
    boolean existsByUserId(Long userId);
}
