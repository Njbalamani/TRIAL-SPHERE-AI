package com.trialsphere.repository;
import com.trialsphere.domain.DataQuery; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface DataQueryRepository extends JpaRepository<DataQuery, Long> {
    List<DataQuery> findByStudyId(Long studyId);
}
