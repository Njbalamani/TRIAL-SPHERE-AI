package com.trialsphere.repository;
import com.trialsphere.domain.CrfSubmission; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface CrfSubmissionRepository extends JpaRepository<CrfSubmission, Long> {
    List<CrfSubmission> findByStudyId(Long studyId);
}
