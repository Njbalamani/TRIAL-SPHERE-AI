package com.trialsphere.repository;
import com.trialsphere.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ResearchStudyRepository extends JpaRepository<ResearchStudy, Long> { List<ResearchStudy> findByOrganizationId(Long orgId); }
