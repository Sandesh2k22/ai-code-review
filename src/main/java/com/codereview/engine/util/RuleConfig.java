package com.codereview.engine.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class RuleConfig {

    private static final String RESOURCE = "rules.properties";

    private static final int DEFAULT_MAX_METHOD_LINES = 40;
    private static final int DEFAULT_MAX_METHODS_PER_CLASS = 20;
    private static final int DEFAULT_MAGIC_NUMBER_MAX_ABS = 2;

    private final int maxMethodLines;
    private final int maxMethodsPerClass;
    private final int magicNumberMaxAbs;

    public RuleConfig(int maxMethodLines, int maxMethodsPerClass, int magicNumberMaxAbs) {
        this.maxMethodLines = maxMethodLines;
        this.maxMethodsPerClass = maxMethodsPerClass;
        this.magicNumberMaxAbs = magicNumberMaxAbs;
    }

    public static RuleConfig load() {
        Properties props = new Properties();
        try (InputStream in = RuleConfig.class.getClassLoader().getResourceAsStream(RESOURCE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("Warning: could not read " + RESOURCE + " (" + e.getMessage() + "); using defaults");
        }
        return new RuleConfig(
                intProp(props, "maxMethodLines", DEFAULT_MAX_METHOD_LINES),
                intProp(props, "maxMethodsPerClass", DEFAULT_MAX_METHODS_PER_CLASS),
                intProp(props, "magicNumberMaxAbs", DEFAULT_MAGIC_NUMBER_MAX_ABS)
        );
    }

    public static RuleConfig defaults() {
        return new RuleConfig(
                DEFAULT_MAX_METHOD_LINES,
                DEFAULT_MAX_METHODS_PER_CLASS,
                DEFAULT_MAGIC_NUMBER_MAX_ABS
        );
    }

    private static int intProp(Properties props, String key, int fallback) {
        String raw = props.getProperty(key);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            System.err.println("Warning: invalid value for " + key + " ('" + raw + "'); using " + fallback);
            return fallback;
        }
    }

    public int getMaxMethodLines() {
        return maxMethodLines;
    }

    public int getMaxMethodsPerClass() {
        return maxMethodsPerClass;
    }

    public int getMagicNumberMaxAbs() {
        return magicNumberMaxAbs;
    }
}
