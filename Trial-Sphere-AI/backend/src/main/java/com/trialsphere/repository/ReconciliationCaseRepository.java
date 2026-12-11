package com.trialsphere.repository;
import com.trialsphere.domain.ReconciliationCase; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ReconciliationCaseRepository extends JpaRepository<ReconciliationCase, Long> {
    List<ReconciliationCase> findByStudyId(Long studyId);
}
