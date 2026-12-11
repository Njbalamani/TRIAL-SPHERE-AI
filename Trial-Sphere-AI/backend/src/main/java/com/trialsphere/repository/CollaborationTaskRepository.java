package com.trialsphere.repository;
import com.trialsphere.domain.CollaborationTask; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface CollaborationTaskRepository extends JpaRepository<CollaborationTask, Long> {
    List<CollaborationTask> findByStudyId(Long studyId);
}
