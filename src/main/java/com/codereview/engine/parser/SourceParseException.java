package com.codereview.engine.parser;

/**
 * Thrown when Java source cannot be parsed into an AST (syntactically invalid
 * input). Distinct from I/O problems so callers/APIs can map it to a client
 * error rather than a server error.
 */
public class SourceParseException extends RuntimeException {

    public SourceParseException(String message) {
        super(message);
    }

    public SourceParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
