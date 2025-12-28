package com.codereview.engine.model;

public class Issue {

    private String fileName;
    private String className;
    private String methodName;
    private String type;
    private String severity;
    private int line;

    public Issue(String fileName, String className,
                 String methodName, String type,
                 String severity, int line) {
        this.fileName = fileName;
        this.className = className;
        this.methodName = methodName;
        this.type = type;
        this.severity = severity;
        this.line = line;
    }

    @Override
    public String toString() {
        return String.format(
            "Issue [%s] Severity=%s | Class=%s | Method=%s | Line=%d",
            type, severity, className,
            methodName == null ? "-" : methodName,
            line
        );
    }
}
