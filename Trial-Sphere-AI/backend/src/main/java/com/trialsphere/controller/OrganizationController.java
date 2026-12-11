
package com.trialsphere.controller;
import com.trialsphere.domain.ResearchOrganization; import com.trialsphere.service.ClinicalService;
import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/organizations")
public class OrganizationController {
    private final ClinicalService svc; public OrganizationController(ClinicalService svc){this.svc=svc;}
    @GetMapping public List<ResearchOrganization> list(){ return svc.listOrgs(); }
    @PostMapping public ResearchOrganization create(@RequestBody ResearchOrganization o){ return svc.createOrg(o); }
    @GetMapping("/{id}") public ResearchOrganization get(@PathVariable Long id){ return svc.getOrg(id); }
}
