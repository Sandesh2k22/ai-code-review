package com.codereview.plugins.config;

import com.codereview.plugins.LanguagePlugin;
import com.codereview.plugins.PluginRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.util.Map;

@Configuration
public class PluginAutoConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(PluginAutoConfiguration.class);

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private PluginRegistry pluginRegistry;

    @PostConstruct
    public void registerPlugins() {
        Map<String, LanguagePlugin> plugins = applicationContext.getBeansOfType(LanguagePlugin.class);
        
        logger.info("Found {} language plugins to register", plugins.size());
        
        for (LanguagePlugin plugin : plugins.values()) {
            pluginRegistry.registerPlugin(plugin);
        }
        
        logger.info("Registered plugins for languages: {}", pluginRegistry.getSupportedLanguages());
    }
}
