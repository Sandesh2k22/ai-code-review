package com.codereview.engine.model;

/**
 * Severity of a detected {@link Issue}, ordered from least to most serious.
 * Ordinal order is meaningful and may be relied upon for sorting/filtering.
 */
public enum Severity {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}
