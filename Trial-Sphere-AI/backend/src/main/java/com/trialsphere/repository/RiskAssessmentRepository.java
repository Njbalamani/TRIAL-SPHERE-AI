package com.trialsphere.repository;
import com.trialsphere.domain.RiskAssessment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, Long> {
    List<RiskAssessment> findByStudyId(Long studyId);
}
