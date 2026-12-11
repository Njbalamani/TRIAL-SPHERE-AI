package com.trialsphere.repository;
import com.trialsphere.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ParticipantRepository extends JpaRepository<Participant, Long> { List<Participant> findByStudyId(Long studyId); List<Participant> findBySiteId(Long siteId); long countByStudyId(Long studyId); long countByStudyIdAndStatus(Long studyId, String status); }
