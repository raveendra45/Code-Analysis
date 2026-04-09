package com.inspector.domain.repository;

import com.inspector.domain.model.ScanResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ScanResultRepository extends JpaRepository<ScanResult, UUID> {
    List<ScanResult> findByScanId(UUID scanId);
}
