package com.trialsphere.repository;
import com.trialsphere.domain.StudyBudget; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface StudyBudgetRepository extends JpaRepository<StudyBudget, Long> {
    List<StudyBudget> findByStudyId(Long studyId);
}
