package com.trialsphere.repository;
import com.trialsphere.domain.ContractRecord; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ContractRecordRepository extends JpaRepository<ContractRecord, Long> {
    List<ContractRecord> findByStudyId(Long studyId);
}
