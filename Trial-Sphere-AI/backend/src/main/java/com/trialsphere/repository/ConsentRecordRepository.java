package com.trialsphere.repository;
import com.trialsphere.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ConsentRecordRepository extends JpaRepository<ConsentRecord, Long> { List<ConsentRecord> findByParticipantId(Long participantId); }
