package com.trialsphere.repository;
import com.trialsphere.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ResearchObservationRepository extends JpaRepository<ResearchObservation, Long> { List<ResearchObservation> findByVisitId(Long visitId); }
