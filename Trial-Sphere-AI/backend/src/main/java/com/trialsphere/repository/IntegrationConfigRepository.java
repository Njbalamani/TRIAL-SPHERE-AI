package com.trialsphere.repository;
import com.trialsphere.domain.IntegrationConfig; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface IntegrationConfigRepository extends JpaRepository<IntegrationConfig, Long> {

}
