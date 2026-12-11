package com.trialsphere.service;
import com.trialsphere.domain.AuditEvent; import com.trialsphere.repository.AuditEventRepository; import org.springframework.security.core.Authentication; import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.stereotype.Service;
@Service
public class AuditService {
    private final AuditEventRepository repo;
    public AuditService(AuditEventRepository repo){ this.repo = repo; }
    public void log(String action, String entityType, String entityId, String details){
        String actor = "system";
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a != null && a.isAuthenticated()) actor = a.getName();
        repo.save(AuditEvent.builder().actorEmail(actor).action(action).entityType(entityType).entityId(entityId).details(details).build());
    }
}
