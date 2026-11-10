package com.orienting.service.repository;

import com.orienting.service.entity.CompetitionFileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompetitionFileRepository extends JpaRepository<CompetitionFileEntity, Integer> {

}
