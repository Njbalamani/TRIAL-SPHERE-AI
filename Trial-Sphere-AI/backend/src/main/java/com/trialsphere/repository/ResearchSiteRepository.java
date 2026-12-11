package com.trialsphere.repository;
import com.trialsphere.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ResearchSiteRepository extends JpaRepository<ResearchSite, Long> { List<ResearchSite> findByOrganizationId(Long orgId); }
