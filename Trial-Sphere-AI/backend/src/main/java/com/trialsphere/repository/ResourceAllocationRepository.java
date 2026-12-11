package com.trialsphere.repository;
import com.trialsphere.domain.ResourceAllocation; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ResourceAllocationRepository extends JpaRepository<ResourceAllocation, Long> {
    List<ResourceAllocation> findByStudyId(Long studyId);
}
