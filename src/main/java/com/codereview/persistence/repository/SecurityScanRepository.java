package com.codereview.persistence.repository;

import com.codereview.persistence.entity.SecurityScan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SecurityScanRepository extends JpaRepository<SecurityScan, Long> {

    List<SecurityScan> findByAnalysisId(Long analysisId);

    Optional<SecurityScan> findByAnalysisIdAndScanType(Long analysisId, String scanType);
}
