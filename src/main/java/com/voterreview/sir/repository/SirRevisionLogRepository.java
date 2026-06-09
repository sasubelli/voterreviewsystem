package com.voterreview.sir.repository;

import com.voterreview.sir.domain.SirRevisionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SirRevisionLogRepository extends JpaRepository<SirRevisionLog, Integer> {
}
