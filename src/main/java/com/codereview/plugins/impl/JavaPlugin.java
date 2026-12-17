package com.codereview.plugins.impl;

import com.codereview.engine.analyzer.RuleEngine;
import com.codereview.engine.model.Issue;
import com.codereview.engine.parser.JavaASTParser;
import com.codereview.plugins.LanguagePlugin;
import com.github.javaparser.ast.CompilationUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

@Component
public class JavaPlugin implements LanguagePlugin {

    private static final Logger logger = LoggerFactory.getLogger(JavaPlugin.class);

    @Autowired
    private JavaASTParser parser;

    @Autowired
    private RuleEngine ruleEngine;

    @Override
    public String getLanguage() {
        return "Java";
    }

    @Override
    public String[] getFileExtensions() {
        return new String[]{".java"};
    }

    @Override
    public boolean supports(String fileName) {
        return fileName.endsWith(".java");
    }

    @Override
    public List<Issue> analyze(File file) {
        logger.info("Analyzing Java file: {}", file.getName());
        try {
            CompilationUnit cu = parser.parse(file);
            return ruleEngine.execute(cu, file.getName());
        } catch (Exception e) {
            logger.error("Failed to analyze Java file: {}", file, e);
            return List.of();
        }
    }

    @Override
    public CompilationUnit parse(File file) {
        try {
            return parser.parse(file);
        } catch (Exception e) {
            logger.error("Failed to parse Java file: {}", file, e);
            return null;
        }
    }
}
