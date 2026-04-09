package com.inspector.domain.repository;

import com.inspector.domain.model.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    Page<Project> findByUserId(UUID userId, Pageable pageable);
    Page<Project> findByTeamId(UUID teamId, Pageable pageable);
    Optional<Project> findByIdAndUserId(UUID id, UUID userId);
    Optional<Project> findByIdAndTeamId(UUID id, UUID teamId);
}
