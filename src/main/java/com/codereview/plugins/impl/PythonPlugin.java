package com.codereview.plugins.impl;

import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.model.Severity;
import com.codereview.plugins.LanguagePlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PythonPlugin implements LanguagePlugin {

    private static final Logger logger = LoggerFactory.getLogger(PythonPlugin.class);

    private static final Pattern LONG_FUNCTION_PATTERN = Pattern.compile("^def \\w+\\(.*\\):");
    private static final Pattern NESTED_LOOP_PATTERN = Pattern.compile("(for\\s+\\w+\\s+in|while\\s+).*");
    private static final Pattern PRINT_PATTERN = Pattern.compile("print\\s*\\(");
    private static final Pattern EXCEPT_PATTERN = Pattern.compile("except\\s*:");

    @Override
    public String getLanguage() {
        return "Python";
    }

    @Override
    public String[] getFileExtensions() {
        return new String[]{".py"};
    }

    @Override
    public boolean supports(String fileName) {
        return fileName.endsWith(".py");
    }

    @Override
    public List<Issue> analyze(File file) {
        logger.info("Analyzing Python file: {}", file.getName());
        List<Issue> issues = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            int indentLevel = 0;
            boolean inFunction = false;
            int functionStartLine = 0;
            int functionLineCount = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmedLine = line.trim();

                if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                    continue;
                }

                int currentIndent = getIndentLevel(line);
                indentLevel = currentIndent;

                Matcher functionMatcher = LONG_FUNCTION_PATTERN.matcher(trimmedLine);
                if (functionMatcher.find()) {
                    inFunction = true;
                    functionStartLine = lineNumber;
                    functionLineCount = 0;
                }

                if (inFunction) {
                    functionLineCount++;
                    if (currentIndent == 0 && !trimmedLine.startsWith("def ")) {
                        inFunction = false;
                        if (functionLineCount > 40) {
                            issues.add(new Issue(
                                    file.getName(),
                                    "",
                                    "",
                                    IssueType.LONG_METHOD,
                                    Severity.HIGH,
                                    functionStartLine
                            ));
                        }
                    }
                }

                Matcher printMatcher = PRINT_PATTERN.matcher(trimmedLine);
                if (printMatcher.find()) {
                    issues.add(new Issue(
                            file.getName(),
                            "",
                            "",
                            IssueType.CODE_SMELL,
                            Severity.LOW,
                            lineNumber
                    ));
                }

                Matcher exceptMatcher = EXCEPT_PATTERN.matcher(trimmedLine);
                if (exceptMatcher.find()) {
                    String nextLine = reader.readLine();
                    if (nextLine != null && nextLine.trim().isEmpty() || 
                        (nextLine != null && (nextLine.trim().startsWith("pass") || nextLine.trim().startsWith("continue")))) {
                        issues.add(new Issue(
                                file.getName(),
                                "",
                                "",
                                IssueType.CODE_SMELL,
                                Severity.MEDIUM,
                                lineNumber
                        ));
                    }
                }
            }

        } catch (IOException e) {
            logger.error("Failed to analyze Python file: {}", file, e);
        }

        return issues;
    }

    private int getIndentLevel(String line) {
        int spaces = 0;
        for (char c : line.toCharArray()) {
            if (c == ' ') {
                spaces++;
            } else if (c == '\t') {
                spaces += 4;
            } else {
                break;
            }
        }
        return spaces / 4;
    }
}
