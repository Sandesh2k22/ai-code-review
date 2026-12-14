package com.codereview.persistence.repository;

import com.codereview.persistence.entity.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.model.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {

    List<Issue> findByAnalysisId(Long analysisId);

    List<Issue> findByAnalysisIdAndSeverity(Long analysisId, Severity severity);

    List<Issue> findByAnalysisIdAndIssueType(Long analysisId, IssueType issueType);

    List<Issue> findByFileName(String fileName);

    List<Issue> findBySeverity(Severity severity);

    List<Issue> findByIssueType(IssueType issueType);
}
