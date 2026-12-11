package com.trialsphere.repository;
import com.trialsphere.domain.QualityEvent; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface QualityEventRepository extends JpaRepository<QualityEvent, Long> {
    List<QualityEvent> findByStudyId(Long studyId);
}
