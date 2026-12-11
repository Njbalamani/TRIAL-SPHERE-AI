package com.trialsphere.repository;
import com.trialsphere.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface DocumentRecordRepository extends JpaRepository<DocumentRecord, Long> { List<DocumentRecord> findByStudyId(Long studyId); }
