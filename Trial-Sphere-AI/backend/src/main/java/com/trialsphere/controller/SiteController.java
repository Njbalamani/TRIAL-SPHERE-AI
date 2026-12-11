
package com.trialsphere.controller;
import com.trialsphere.domain.*; import com.trialsphere.service.ClinicalService;
import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/sites")
public class SiteController {
    private final ClinicalService svc; public SiteController(ClinicalService svc){this.svc=svc;}
    @GetMapping public List<ResearchSite> list(){ return svc.listSites(); }
    @PostMapping public ResearchSite create(@RequestBody ResearchSite s){ return svc.createSite(s); }
    @GetMapping("/{id}") public ResearchSite get(@PathVariable Long id){ return svc.getSite(id); }
    @PutMapping("/{id}") public ResearchSite update(@PathVariable Long id, @RequestBody ResearchSite s){ return svc.updateSite(id,s); }
}
