package com.inspector.domain.repository;

import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import com.inspector.domain.model.Issue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IssueRepository extends JpaRepository<Issue, UUID> {
    List<Issue> findByScanId(UUID scanId);
    List<Issue> findByScanIdAndSeverity(UUID scanId, IssueSeverity severity);
    List<Issue> findByScanIdAndCategory(UUID scanId, IssueCategory category);
}
