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
public class JavaScriptPlugin implements LanguagePlugin {

    private static final Logger logger = LoggerFactory.getLogger(JavaScriptPlugin.class);

    private static final Pattern LONG_FUNCTION_PATTERN = Pattern.compile("^function\\s+\\w+\\s*\\(|^\\w+\\s*:\\s*function\\s*\\(|^\\w+\\s*=\\s*\\(?\\s*function");
    private static final Pattern VAR_PATTERN = Pattern.compile("\\bvar\\s+");
    private static final Pattern CONSOLE_LOG_PATTERN = Pattern.compile("console\\.log\\s*\\(");
    private static final Pattern EQUALS_PATTERN = Pattern.compile("==\\s*[^=]");
    private static final Pattern DEBUGGER_PATTERN = Pattern.compile("\\bdebugger\\b");

    @Override
    public String getLanguage() {
        return "JavaScript";
    }

    @Override
    public String[] getFileExtensions() {
        return new String[]{".js", ".jsx"};
    }

    @Override
    public boolean supports(String fileName) {
        return fileName.endsWith(".js") || fileName.endsWith(".jsx");
    }

    @Override
    public List<Issue> analyze(File file) {
        logger.info("Analyzing JavaScript file: {}", file.getName());
        List<Issue> issues = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            int braceLevel = 0;
            boolean inFunction = false;
            int functionStartLine = 0;
            int functionLineCount = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmedLine = line.trim();

                if (trimmedLine.isEmpty() || trimmedLine.startsWith("//") || trimmedLine.startsWith("/*")) {
                    continue;
                }

                braceLevel += countChar(line, '{') - countChar(line, '}');

                Matcher functionMatcher = LONG_FUNCTION_PATTERN.matcher(trimmedLine);
                if (functionMatcher.find()) {
                    inFunction = true;
                    functionStartLine = lineNumber;
                    functionLineCount = 0;
                }

                if (inFunction) {
                    functionLineCount++;
                    if (braceLevel == 0 && !trimmedLine.startsWith("function")) {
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

                Matcher varMatcher = VAR_PATTERN.matcher(trimmedLine);
                if (varMatcher.find()) {
                    issues.add(new Issue(
                            file.getName(),
                            "",
                            "",
                            IssueType.CODE_SMELL,
                            Severity.MEDIUM,
                            lineNumber
                    ));
                }

                Matcher consoleLogMatcher = CONSOLE_LOG_PATTERN.matcher(trimmedLine);
                if (consoleLogMatcher.find()) {
                    issues.add(new Issue(
                            file.getName(),
                            "",
                            "",
                            IssueType.CODE_SMELL,
                            Severity.LOW,
                            lineNumber
                    ));
                }

                Matcher equalsMatcher = EQUALS_PATTERN.matcher(trimmedLine);
                if (equalsMatcher.find()) {
                    issues.add(new Issue(
                            file.getName(),
                            "",
                            "",
                            IssueType.BUG_RISK,
                            Severity.MEDIUM,
                            lineNumber
                    ));
                }

                Matcher debuggerMatcher = DEBUGGER_PATTERN.matcher(trimmedLine);
                if (debuggerMatcher.find()) {
                    issues.add(new Issue(
                            file.getName(),
                            "",
                            "",
                            IssueType.CODE_SMELL,
                            Severity.HIGH,
                            lineNumber
                    ));
                }
            }

        } catch (IOException e) {
            logger.error("Failed to analyze JavaScript file: {}", file, e);
        }

        return issues;
    }

    private int countChar(String str, char ch) {
        int count = 0;
        for (char c : str.toCharArray()) {
            if (c == ch) {
                count++;
            }
        }
        return count;
    }
}
