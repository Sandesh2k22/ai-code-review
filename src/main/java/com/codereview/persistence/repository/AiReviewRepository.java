package com.codereview.persistence.repository;

import com.codereview.persistence.entity.AiReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AiReviewRepository extends JpaRepository<AiReview, Long> {

    Optional<AiReview> findByAnalysisId(Long analysisId);
}
