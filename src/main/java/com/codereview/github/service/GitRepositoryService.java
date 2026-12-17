package com.codereview.github.service;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class GitRepositoryService {

    private static final Logger logger = LoggerFactory.getLogger(GitRepositoryService.class);

    @Value("${github.temp-dir:/tmp/codereview/repos}")
    private String tempDir;

    @Value("${github.clone.base-url:https://github.com}")
    private String cloneBaseUrl;

    public String cloneRepository(String owner, String repoName, String branch) throws IOException, GitAPIException {
        String repoUrl = String.format("%s/%s/%s.git", cloneBaseUrl, owner, repoName);
        String localPath = Paths.get(tempDir, owner, repoName).toString();

        logger.info("Cloning repository {} from branch {} to {}", repoUrl, branch, localPath);

        File directory = new File(localPath);
        if (directory.exists()) {
            logger.info("Repository already exists at {}, pulling latest changes", localPath);
            try (Git git = Git.open(directory)) {
                git.pull().setRemoteBranchName(branch).call();
            }
        } else {
            Files.createDirectories(directory.getParentFile().toPath());
            Git.cloneRepository()
                    .setURI(repoUrl)
                    .setDirectory(directory)
                    .setBranch(branch)
                    .call();
        }

        logger.info("Repository cloned successfully to {}", localPath);
        return localPath;
    }

    public String cloneRepository(String owner, String repoName) throws IOException, GitAPIException {
        return cloneRepository(owner, repoName, "main");
    }

    public void cleanupRepository(String localPath) {
        try {
            File directory = new File(localPath);
            if (directory.exists()) {
                logger.info("Cleaning up repository at {}", localPath);
                deleteDirectory(directory);
            }
        } catch (IOException e) {
            logger.error("Failed to cleanup repository at {}: {}", localPath, e.getMessage());
        }
    }

    private void deleteDirectory(File directory) throws IOException {
        if (directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteDirectory(file);
                }
            }
        }
        Files.delete(directory.toPath());
    }
}
