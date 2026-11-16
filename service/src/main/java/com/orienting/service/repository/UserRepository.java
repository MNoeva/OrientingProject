package com.orienting.service.repository;

import com.orienting.service.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Integer> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByUcnIgnoreCase(String ucn);
    boolean existsByEmailIgnoreCaseAndUserIdNot(String email, Integer userId);
    boolean existsByUcnIgnoreCaseAndUserIdNot(String ucn, Integer userId);
    Optional<UserEntity> findByEmail(String email);
}
