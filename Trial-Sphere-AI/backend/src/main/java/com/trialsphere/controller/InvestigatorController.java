
package com.trialsphere.controller;
import com.trialsphere.domain.Investigator; import com.trialsphere.service.ClinicalService;
import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/investigators")
public class InvestigatorController {
    private final ClinicalService svc; public InvestigatorController(ClinicalService svc){this.svc=svc;}
    @GetMapping public List<Investigator> list(){ return svc.listInvestigators(); }
    @PostMapping public Investigator create(@RequestBody Investigator i){ return svc.createInvestigator(i); }
}
