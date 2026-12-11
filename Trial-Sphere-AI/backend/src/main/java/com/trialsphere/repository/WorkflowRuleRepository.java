package com.trialsphere.repository;
import com.trialsphere.domain.WorkflowRule; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface WorkflowRuleRepository extends JpaRepository<WorkflowRule, Long> {

}
