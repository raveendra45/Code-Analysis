package com.inspector.domain.repository;

import com.inspector.domain.enums.ScanStatus;
import com.inspector.domain.model.Scan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ScanRepository extends JpaRepository<Scan, UUID> {
    Page<Scan> findByProjectId(UUID projectId, Pageable pageable);
    List<Scan> findByStatusAndCreatedAtBefore(ScanStatus status, Instant before);
    Optional<Scan> findTopByProjectIdOrderByCreatedAtDesc(UUID projectId);
}
