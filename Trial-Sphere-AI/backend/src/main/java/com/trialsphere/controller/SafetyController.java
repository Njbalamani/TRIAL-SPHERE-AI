
package com.trialsphere.controller;
import com.trialsphere.domain.*; import com.trialsphere.service.ClinicalService;
import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/safety")
public class SafetyController {
    private final ClinicalService svc; public SafetyController(ClinicalService svc){this.svc=svc;}
    @GetMapping("/adverse-events") public List<AdverseEvent> listAe(@RequestParam(required=false) Long studyId){ return svc.listAdverseEvents(studyId); }
    @PostMapping("/adverse-events") public AdverseEvent createAe(@RequestBody AdverseEvent e){ return svc.createAdverseEvent(e); }
    @PutMapping("/adverse-events/{id}") public AdverseEvent updateAe(@PathVariable Long id, @RequestBody AdverseEvent e){ return svc.updateAdverseEvent(id,e); }
    @GetMapping("/deviations") public List<ProtocolDeviation> listDev(@RequestParam(required=false) Long studyId){ return svc.listDeviations(studyId); }
    @PostMapping("/deviations") public ProtocolDeviation createDev(@RequestBody ProtocolDeviation d){ return svc.createDeviation(d); }
}
