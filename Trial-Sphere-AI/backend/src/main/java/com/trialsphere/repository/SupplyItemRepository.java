package com.trialsphere.repository;
import com.trialsphere.domain.SupplyItem; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface SupplyItemRepository extends JpaRepository<SupplyItem, Long> {
    List<SupplyItem> findByStudyId(Long studyId);
}
