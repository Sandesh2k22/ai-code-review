package com.codereview.engine;

import com.codereview.engine.analyzer.RuleEngine;
import com.codereview.engine.model.AnalysisReport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.parser.JavaASTParser;
import com.codereview.engine.report.ConsoleReportFormatter;
import com.codereview.engine.report.JsonReportFormatter;
import com.codereview.engine.report.ReportFormatter;
import com.github.javaparser.ast.CompilationUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.List;

public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);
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
            logger.error("Source file not found: {}", file.getAbsolutePath());
            System.exit(1);
        }

        logger.info("Analyzing file: {}", file.getAbsolutePath());
        JavaASTParser parser = new JavaASTParser();
        CompilationUnit cu = parser.parse(file);

        RuleEngine engine = new RuleEngine();
        List<Issue> issues = engine.execute(cu, file.getName());

        AnalysisReport report = new AnalysisReport(file.getName(), issues);
        ReportFormatter formatter = formatterFor(format);

        System.out.println(formatter.format(report));
        logger.info("Analysis complete. Total issues: {}", report.getTotalIssues());
    }

    private static ReportFormatter formatterFor(String format) {
        return switch (format) {
            case "json" -> new JsonReportFormatter();
            case "text", "console" -> new ConsoleReportFormatter();
            default -> {
                logger.warn("Unknown format '{}'; using text", format);
                yield new ConsoleReportFormatter();
            }
        };
    }
}
