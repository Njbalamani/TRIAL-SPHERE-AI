package com.trialsphere.repository;
import com.trialsphere.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ProtocolDeviationRepository extends JpaRepository<ProtocolDeviation, Long> { List<ProtocolDeviation> findByStudyId(Long studyId); }
