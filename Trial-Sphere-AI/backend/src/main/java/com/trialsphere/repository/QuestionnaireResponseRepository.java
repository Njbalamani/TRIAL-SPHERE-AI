package com.trialsphere.repository;
import com.trialsphere.domain.QuestionnaireResponse; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface QuestionnaireResponseRepository extends JpaRepository<QuestionnaireResponse, Long> {
    List<QuestionnaireResponse> findByQuestionnaireId(Long questionnaireId);
}
