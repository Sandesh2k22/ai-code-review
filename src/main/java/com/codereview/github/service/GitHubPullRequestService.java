package com.codereview.github.service;

import com.codereview.engine.analyzer.RuleEngine;
import com.codereview.engine.model.Issue;
import com.codereview.engine.model.Severity;
import com.codereview.engine.parser.JavaASTParser;
import com.codereview.github.dto.GitHubWebhookEvent;
import com.codereview.persistence.entity.Analysis;
import com.codereview.persistence.entity.CodeRepository;
import com.codereview.persistence.repository.AnalysisRepository;
import com.codereview.persistence.repository.CodeRepositoryRepository;
import com.codereview.persistence.repository.IssueRepository;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.kohsuke.github.GHRepository;
import org.kohsuke.github.GitHub;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GitHubPullRequestService {

    private static final Logger logger = LoggerFactory.getLogger(GitHubPullRequestService.class);

    @Autowired
    private GitRepositoryService gitRepositoryService;

    @Autowired
    private JavaASTParser javaParser;

    @Autowired
    private RuleEngine ruleEngine;

    @Autowired
    private AnalysisRepository analysisRepository;

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private CodeRepositoryRepository codeRepositoryRepository;

    @Value("${github.api.token}")
    private String githubToken;

    public Analysis analyzePullRequest(GitHubWebhookEvent event) throws IOException, GitAPIException {
        GitHubWebhookEvent.Repository repo = event.getRepository();
        GitHubWebhookEvent.PullRequest pr = event.getPullRequest();
        GitHubWebhookEvent.PullRequest.Head head = pr.getHead();

        String owner = repo.getFullName().split("/")[0];
        String repoName = repo.getName();
        String branch = head.getRef();
        String commitHash = head.getSha();

        logger.info("Analyzing PR #{} for {}/{} on branch {}", pr.getNumber(), owner, repoName, branch);

        String localPath = gitRepositoryService.cloneRepository(owner, repoName, branch);

        try {
            Analysis analysis = analyzeRepository(localPath, repo.getFullName(), branch, commitHash);
            return analysis;
        } finally {
            gitRepositoryService.cleanupRepository(localPath);
        }
    }

    private Analysis analyzeRepository(String localPath, String repoFullName, String branch, String commitHash) {
        Analysis analysis = new Analysis();
        analysis.setRepositoryId(findOrCreateRepository(repoFullName).getId());
        analysis.setBranch(branch);
        analysis.setCommitHash(commitHash);
        analysis.setStatus(Analysis.AnalysisStatus.RUNNING);

        analysis = analysisRepository.save(analysis);

        try {
            List<Issue> engineIssues = analyzeJavaFiles(localPath);
            
            int totalIssues = engineIssues.size();
            analysis.setTotalIssues(totalIssues);
            analysis.setCriticalCount((int) engineIssues.stream().filter(i -> i.getSeverity() == com.codereview.engine.model.Severity.CRITICAL).count());
            analysis.setHighCount((int) engineIssues.stream().filter(i -> i.getSeverity() == com.codereview.engine.model.Severity.HIGH).count());
            analysis.setMediumCount((int) engineIssues.stream().filter(i -> i.getSeverity() == com.codereview.engine.model.Severity.MEDIUM).count());
            analysis.setLowCount((int) engineIssues.stream().filter(i -> i.getSeverity() == com.codereview.engine.model.Severity.LOW).count());
            analysis.setStatus(Analysis.AnalysisStatus.COMPLETED);

            analysis = analysisRepository.save(analysis);

            for (Issue engineIssue : engineIssues) {
                com.codereview.persistence.entity.Issue issue = new com.codereview.persistence.entity.Issue();
                issue.setAnalysisId(analysis.getId());
                issue.setIssueType(engineIssue.getType());
                issue.setSeverity(engineIssue.getSeverity());
                issue.setFileName(engineIssue.getFileName());
                issue.setLineNumber(engineIssue.getLine());
                issue.setDescription(engineIssue.getType().getLabel());
                issueRepository.save(issue);
            }

            logger.info("Analysis completed for {}: {} issues found", repoFullName, totalIssues);
        } catch (Exception e) {
            logger.error("Analysis failed for {}", repoFullName, e);
            analysis.setStatus(Analysis.AnalysisStatus.FAILED);
            analysisRepository.save(analysis);
        }

        return analysis;
    }

    private List<Issue> analyzeJavaFiles(String localPath) throws IOException {
        Path repoPath = Paths.get(localPath);
        List<File> javaFiles = Files.walk(repoPath)
                .filter(p -> p.toString().endsWith(".java"))
                .map(Path::toFile)
                .collect(Collectors.toList());

        return javaFiles.stream()
                .flatMap(file -> {
                    try {
                        return ruleEngine.execute(javaParser.parse(file), file.getName()).stream();
                    } catch (Exception e) {
                        logger.error("Failed to analyze file: {}", file, e);
                        return java.util.stream.Stream.empty();
                    }
                })
                .collect(Collectors.toList());
    }

    private CodeRepository findOrCreateRepository(String fullName) {
        String[] parts = fullName.split("/");
        String owner = parts[0];
        String name = parts[1];

        return codeRepositoryRepository.findByUrl("https://github.com/" + fullName)
                .orElseGet(() -> {
                    CodeRepository repo = new CodeRepository();
                    repo.setUserId(1L);
                    repo.setName(name);
                    repo.setUrl("https://github.com/" + fullName);
                    repo.setCloneUrl("https://github.com/" + fullName + ".git");
                    repo.setDefaultBranch("main");
                    return codeRepositoryRepository.save(repo);
                });
    }
}
