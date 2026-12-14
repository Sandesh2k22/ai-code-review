package com.codereview.api.config;

import com.codereview.engine.analyzer.RuleEngine;
import com.codereview.engine.parser.JavaASTParser;
import com.codereview.engine.util.RuleConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EngineConfig {

    @Bean
    public RuleConfig ruleConfig() {
        return RuleConfig.load();
    }

    @Bean
    public RuleEngine ruleEngine(RuleConfig ruleConfig) {
        return new RuleEngine(ruleConfig);
    }

    @Bean
    public JavaASTParser javaAstParser() {
        return new JavaASTParser();
    }
}
