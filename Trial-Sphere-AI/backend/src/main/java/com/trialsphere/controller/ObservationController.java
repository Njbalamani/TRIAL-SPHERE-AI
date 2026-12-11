
package com.trialsphere.controller;
import com.trialsphere.domain.ResearchObservation; import com.trialsphere.service.ClinicalService;
import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/observations")
public class ObservationController {
    private final ClinicalService svc; public ObservationController(ClinicalService svc){this.svc=svc;}
    @GetMapping public List<ResearchObservation> list(@RequestParam(required=false) Long visitId){ return svc.listObservations(visitId); }
    @PostMapping public ResearchObservation create(@RequestBody ResearchObservation o){ return svc.createObservation(o); }
}
