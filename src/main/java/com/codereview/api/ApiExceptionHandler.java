package com.codereview.api;

import com.codereview.api.dto.ErrorResponse;
import com.codereview.engine.parser.SourceParseException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Translates domain/validation exceptions into consistent JSON error responses. */
@RestControllerAdvice
public class ApiExceptionHandler {

    /** Invalid Java source supplied by the client. */
    @ExceptionHandler(SourceParseException.class)
    public ResponseEntity<ErrorResponse> handleParse(SourceParseException ex) {
        return badRequest(ex.getMessage());
    }

    /** Bean-validation failures on the request body. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .orElse("Validation failed");
        return badRequest(message);
    }

    private ResponseEntity<ErrorResponse> badRequest(String message) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Bad Request", message));
    }
}
