package com.codereview.engine.model;

import java.util.Objects;

/**
 * Immutable description of a single finding produced by a rule: what kind of
 * issue, how severe, and where it was found.
 */
public final class Issue {

    private final String fileName;
    private final String className;
    private final String methodName;
    private final IssueType type;
    private final Severity severity;
    private final int line;

    public Issue(String fileName, String className, String methodName,
                 IssueType type, Severity severity, int line) {
        this.fileName = fileName;
        this.className = className;
        this.methodName = methodName;
        this.type = Objects.requireNonNull(type, "type");
        this.severity = Objects.requireNonNull(severity, "severity");
        this.line = line;
    }

    public String getFileName() {
        return fileName;
    }

    public String getClassName() {
        return className;
    }

    public String getMethodName() {
        return methodName;
    }

    public IssueType getType() {
        return type;
    }

    public Severity getSeverity() {
        return severity;
    }

    public int getLine() {
        return line;
    }

    @Override
    public String toString() {
        return String.format(
                "Issue [%s] Severity=%s | Class=%s | Method=%s | Line=%d",
                type.getLabel(), severity, className,
                methodName == null ? "-" : methodName,
                line
        );
    }
}
