package com.inspector.domain.enums;

/**
 * Severity levels ordered from most to least critical.
 * Used for sorting, scoring, and UI badge colouring.
 */
public enum IssueSeverity {
    CRITICAL,   // Score impact: -20 points
    HIGH,       // Score impact: -10 points
    MEDIUM,     // Score impact:  -5 points
    LOW,        // Score impact:  -2 points
    INFO        // Score impact:   0 points
}
