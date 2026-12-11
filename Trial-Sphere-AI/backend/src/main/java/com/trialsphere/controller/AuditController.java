
package com.trialsphere.controller;
import com.trialsphere.domain.AuditEvent; import com.trialsphere.repository.AuditEventRepository;
import org.springframework.web.bind.annotation.*; import java.util.*; import java.util.stream.Collectors;
@RestController @RequestMapping("/api/audit")
public class AuditController {
    private final AuditEventRepository repo; public AuditController(AuditEventRepository repo){this.repo=repo;}
    @GetMapping public List<AuditEvent> list(){ return repo.findAll().stream().sorted(Comparator.comparing(AuditEvent::getTimestamp).reversed()).limit(200).collect(Collectors.toList()); }
}
