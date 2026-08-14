package com.cth.sdm.repository;

import com.cth.sdm.entity.DocumentHeader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentHeaderRepository extends JpaRepository<DocumentHeader, Long> {
    List<DocumentHeader> findByPhaseNum(Integer phaseNum);
    List<DocumentHeader> findByAppCode(String appCode);
    List<DocumentHeader> findByStatus(String status);
}
