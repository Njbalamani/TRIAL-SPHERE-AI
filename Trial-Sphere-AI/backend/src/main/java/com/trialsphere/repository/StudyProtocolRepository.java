package com.trialsphere.repository;
import com.trialsphere.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface StudyProtocolRepository extends JpaRepository<StudyProtocol, Long> { List<StudyProtocol> findByStudyId(Long studyId); }
