package com.santander.cqrs.infrastructure.repository;

import com.santander.cqrs.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByLogin(String login);
    
    Optional<User> findByCpf(String cpf);
    
    boolean existsByLogin(String login);
    
    boolean existsByCpf(String cpf);
}
