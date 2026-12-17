package com.codereview.engine.model;

public enum IssueType {

    LONG_METHOD("Long Method"),
    GOD_CLASS("God Class"),
    NESTED_LOOP("Nested Loop Detected"),
    EMPTY_CATCH("Empty Catch Block"),
    MAGIC_NUMBER("Magic Number"),
    HARDCODED_SECRET("Hardcoded Secret"),
    CODE_SMELL("Code Smell"),
    BUG_RISK("Bug Risk");

    private final String label;

    IssueType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
