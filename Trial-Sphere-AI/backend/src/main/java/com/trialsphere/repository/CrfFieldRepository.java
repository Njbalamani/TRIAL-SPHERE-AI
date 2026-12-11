package com.trialsphere.repository;
import com.trialsphere.domain.CrfField; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface CrfFieldRepository extends JpaRepository<CrfField, Long> {
    List<CrfField> findByFormIdOrderBySortOrderAsc(Long formId);
}
