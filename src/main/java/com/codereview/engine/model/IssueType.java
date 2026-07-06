package com.codereview.engine.model;

/**
 * Catalogue of code-quality / security issues the engine can report.
 *
 * <p>Each constant carries a human-readable {@link #getLabel() label} which is
 * the single source of truth for how the issue appears in reports. Keeping the
 * label here (rather than as a magic string in each rule) prevents drift.
 */
public enum IssueType {

    LONG_METHOD("Long Method"),
    GOD_CLASS("God Class"),
    NESTED_LOOP("Nested Loop Detected"),
    EMPTY_CATCH("Empty Catch Block"),
    MAGIC_NUMBER("Magic Number"),
    HARDCODED_SECRET("Hardcoded Secret");

    private final String label;

    IssueType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
