package com.trialsphere.repository;
import com.trialsphere.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface TrialMilestoneRepository extends JpaRepository<TrialMilestone, Long> { List<TrialMilestone> findByStudyId(Long studyId); }
