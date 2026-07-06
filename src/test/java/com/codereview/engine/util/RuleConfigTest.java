package com.codereview.engine.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RuleConfigTest {

    @Test
    void defaultsAreApplied() {
        RuleConfig config = RuleConfig.defaults();
        assertEquals(40, config.getMaxMethodLines());
        assertEquals(20, config.getMaxMethodsPerClass());
        assertEquals(2, config.getMagicNumberMaxAbs());
    }

    @Test
    void loadReadsPropertiesFromClasspath() {
        // rules.properties on the classpath sets maxMethodLines=40.
        RuleConfig config = RuleConfig.load();
        assertEquals(40, config.getMaxMethodLines());
    }

    @Test
    void explicitValuesAreHonoured() {
        RuleConfig config = new RuleConfig(5, 3, 1);
        assertEquals(5, config.getMaxMethodLines());
        assertEquals(3, config.getMaxMethodsPerClass());
        assertEquals(1, config.getMagicNumberMaxAbs());
    }
}
