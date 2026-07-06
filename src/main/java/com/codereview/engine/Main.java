package com.codereview.engine;

import com.codereview.engine.analyzer.RuleEngine;
import com.codereview.engine.model.AnalysisReport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.parser.JavaASTParser;
import com.codereview.engine.report.ConsoleReportFormatter;
import com.codereview.engine.report.JsonReportFormatter;
import com.codereview.engine.report.ReportFormatter;
import com.github.javaparser.ast.CompilationUnit;

import java.io.File;
import java.util.List;

/**
 * Command-line entry point.
 *
 * <p>Usage: {@code Main [path/to/File.java] [--format=text|json]}
 * (defaults to the bundled sample file and text output).
 */
public class Main {

    private static final String DEFAULT_FILE = "src/main/resources/sample/SampleTest.java";

    public static void main(String[] args) {

        String path = DEFAULT_FILE;
        String format = "text";
        for (String arg : args) {
            if (arg.startsWith("--format=")) {
                format = arg.substring("--format=".length()).trim().toLowerCase();
            } else if (!arg.startsWith("--")) {
                path = arg;
            }
        }

        File file = new File(path);
        if (!file.exists()) {
            System.err.println("Source file not found: " + file.getAbsolutePath());
            System.exit(1);
        }

        JavaASTParser parser = new JavaASTParser();
        CompilationUnit cu = parser.parse(file);

        RuleEngine engine = new RuleEngine();
        List<Issue> issues = engine.execute(cu, file.getName());

        AnalysisReport report = new AnalysisReport(file.getName(), issues);
        ReportFormatter formatter = formatterFor(format);

        System.out.println(formatter.format(report));
    }

    private static ReportFormatter formatterFor(String format) {
        return switch (format) {
            case "json" -> new JsonReportFormatter();
            case "text", "console" -> new ConsoleReportFormatter();
            default -> {
                System.err.println("Unknown format '" + format + "'; using text");
                yield new ConsoleReportFormatter();
            }
        };
    }
}
