package com.trialsphere.repository;
import com.trialsphere.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface EligibilityAssessmentRepository extends JpaRepository<EligibilityAssessment, Long> { List<EligibilityAssessment> findByParticipantId(Long participantId); }
