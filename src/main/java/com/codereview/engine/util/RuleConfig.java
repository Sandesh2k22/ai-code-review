package com.codereview.engine.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Externalised, overridable thresholds for the rules.
 *
 * <p>Values are loaded from {@code rules.properties} on the classpath when
 * present; any missing key falls back to a safe built-in default. This replaces
 * the previous {@code public static final} constants, which baked test-only
 * values into the binary and could not be tuned per project.
 */
public final class RuleConfig {

    private static final String RESOURCE = "rules.properties";

    // Built-in defaults (used when a property is absent).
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

    /** Loads configuration from the classpath, falling back to defaults. */
    public static RuleConfig load() {
        Properties props = new Properties();
        try (InputStream in = RuleConfig.class.getClassLoader().getResourceAsStream(RESOURCE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            // Non-fatal: proceed with defaults rather than failing analysis.
            System.err.println("Warning: could not read " + RESOURCE + " (" + e.getMessage() + "); using defaults");
        }
        return new RuleConfig(
                intProp(props, "maxMethodLines", DEFAULT_MAX_METHOD_LINES),
                intProp(props, "maxMethodsPerClass", DEFAULT_MAX_METHODS_PER_CLASS),
                intProp(props, "magicNumberMaxAbs", DEFAULT_MAGIC_NUMBER_MAX_ABS)
        );
    }

    /** Default configuration with no external overrides. */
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

    /** Absolute integer values at or below this are treated as non-magic (e.g. 0,1,2). */
    public int getMagicNumberMaxAbs() {
        return magicNumberMaxAbs;
    }
}
