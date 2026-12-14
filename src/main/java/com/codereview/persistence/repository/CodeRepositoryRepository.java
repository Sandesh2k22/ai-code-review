package com.codereview.persistence.repository;

import com.codereview.persistence.entity.CodeRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CodeRepositoryRepository extends JpaRepository<CodeRepository, Long> {

    List<CodeRepository> findByUserId(Long userId);

    List<CodeRepository> findByUserIdAndIsActiveTrue(Long userId);

    Optional<CodeRepository> findByUserIdAndName(Long userId, String name);

    Optional<CodeRepository> findByUrl(String url);

    boolean existsByUserIdAndName(Long userId, String name);
}
