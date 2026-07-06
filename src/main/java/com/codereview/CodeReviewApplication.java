package com.codereview;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot entry point for the analysis service.
 *
 * <p>Component scanning is rooted at {@code com.codereview}, so both the web
 * {@code api} layer and the {@code engine} core are on the classpath; only the
 * {@code api} package declares Spring components.
 */
@SpringBootApplication
public class CodeReviewApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodeReviewApplication.class, args);
    }
}
