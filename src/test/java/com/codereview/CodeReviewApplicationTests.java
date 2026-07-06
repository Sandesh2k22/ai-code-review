package com.codereview;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** Verifies the Spring application context wires together successfully. */
@SpringBootTest
class CodeReviewApplicationTests {

    @Test
    void contextLoads() {
        // Fails if any bean cannot be constructed/injected.
    }
}
