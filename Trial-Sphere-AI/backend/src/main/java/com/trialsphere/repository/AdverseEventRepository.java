package com.trialsphere.repository;
import com.trialsphere.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface AdverseEventRepository extends JpaRepository<AdverseEvent, Long> { List<AdverseEvent> findByStudyId(Long studyId); }
