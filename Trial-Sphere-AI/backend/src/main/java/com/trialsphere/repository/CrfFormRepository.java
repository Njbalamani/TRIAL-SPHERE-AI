package com.trialsphere.repository;
import com.trialsphere.domain.CrfForm; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface CrfFormRepository extends JpaRepository<CrfForm, Long> {
    List<CrfForm> findByStudyId(Long studyId);
}
