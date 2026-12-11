package com.trialsphere.repository;
import com.trialsphere.domain.Notification; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface NotificationRepository extends JpaRepository<Notification, Long> {

}
