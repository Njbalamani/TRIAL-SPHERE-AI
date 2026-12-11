package com.trialsphere.repository;
import com.trialsphere.domain.Questionnaire; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface QuestionnaireRepository extends JpaRepository<Questionnaire, Long> {
    List<Questionnaire> findByStudyId(Long studyId);
}
