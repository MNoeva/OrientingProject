package com.orienting.service.repository;

import com.orienting.service.entity.ClubEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClubRepository extends JpaRepository<ClubEntity, Integer> {
    boolean existsByClubNameIgnoreCase(String name);
    boolean existsByClubNameIgnoreCaseAndClubIdNot(String clubName, Integer clubId);

}
