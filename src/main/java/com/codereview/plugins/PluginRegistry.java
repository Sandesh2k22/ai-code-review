package com.codereview.plugins;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PluginRegistry {

    private static final Logger logger = LoggerFactory.getLogger(PluginRegistry.class);

    private final Map<String, LanguagePlugin> plugins = new ConcurrentHashMap<>();

    public void registerPlugin(LanguagePlugin plugin) {
        logger.info("Registering language plugin: {}", plugin.getLanguage());
        plugins.put(plugin.getLanguage(), plugin);
    }

    public LanguagePlugin getPlugin(String language) {
        return plugins.get(language);
    }

    public LanguagePlugin getPluginForFile(String fileName) {
        for (LanguagePlugin plugin : plugins.values()) {
            if (plugin.supports(fileName)) {
                return plugin;
            }
        }
        return null;
    }

    public List<LanguagePlugin> getAllPlugins() {
        return new ArrayList<>(plugins.values());
    }

    public List<String> getSupportedLanguages() {
        return new ArrayList<>(plugins.keySet());
    }

    public List<String> getSupportedExtensions() {
        List<String> extensions = new ArrayList<>();
        for (LanguagePlugin plugin : plugins.values()) {
            for (String ext : plugin.getFileExtensions()) {
                extensions.add(ext);
            }
        }
        return extensions;
    }
}
