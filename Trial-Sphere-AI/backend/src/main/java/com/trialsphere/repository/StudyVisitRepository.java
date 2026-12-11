package com.trialsphere.repository;
import com.trialsphere.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface StudyVisitRepository extends JpaRepository<StudyVisit, Long> { List<StudyVisit> findByParticipantId(Long participantId); List<StudyVisit> findByStudyId(Long studyId); }
