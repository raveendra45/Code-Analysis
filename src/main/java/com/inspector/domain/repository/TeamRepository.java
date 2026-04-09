package com.inspector.domain.repository;

import com.inspector.domain.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TeamRepository extends JpaRepository<Team, UUID> {
    Optional<Team> findBySlug(String slug);
    boolean existsBySlug(String slug);
}
