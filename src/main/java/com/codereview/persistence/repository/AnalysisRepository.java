package com.codereview.persistence.repository;

import com.codereview.persistence.entity.Analysis;
import com.codereview.persistence.entity.Analysis.AnalysisStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnalysisRepository extends JpaRepository<Analysis, Long> {

    List<Analysis> findByRepositoryId(Long repositoryId);

    List<Analysis> findByRepositoryIdOrderByCreatedAtDesc(Long repositoryId);

    List<Analysis> findByStatus(AnalysisStatus status);

    Optional<Analysis> findByRepositoryIdAndCommitHash(Long repositoryId, String commitHash);

    List<Analysis> findByRepositoryIdAndBranch(Long repositoryId, String branch);
}
