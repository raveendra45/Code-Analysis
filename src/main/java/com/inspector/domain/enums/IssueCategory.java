package com.inspector.domain.enums;

/**
 * High-level categories under which every scan issue is classified.
 * Maps directly to dashboard chart sections and PDF report chapters.
 */
public enum IssueCategory {
    /** Code smells, missing annotations, style violations */
    QUALITY,
    /** Spring Security misconfigs, hardcoded secrets, JWT issues */
    SECURITY,
    /** N+1 queries, inefficient repos, missing caching */
    PERFORMANCE,
    /** Spring Boot conventions, anti-patterns, missing configs */
    BEST_PRACTICE
}
