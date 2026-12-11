package com.trialsphere.repository;
import com.trialsphere.domain.MonitoringVisit; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface MonitoringVisitRepository extends JpaRepository<MonitoringVisit, Long> {
    List<MonitoringVisit> findByStudyId(Long studyId);
}
