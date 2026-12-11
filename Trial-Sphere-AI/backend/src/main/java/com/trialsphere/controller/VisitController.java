
package com.trialsphere.controller;
import com.trialsphere.domain.StudyVisit; import com.trialsphere.service.ClinicalService;
import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/visits")
public class VisitController {
    private final ClinicalService svc; public VisitController(ClinicalService svc){this.svc=svc;}
    @GetMapping public List<StudyVisit> list(@RequestParam(required=false) Long studyId, @RequestParam(required=false) Long participantId){ return svc.listVisits(studyId, participantId); }
    @PostMapping public StudyVisit create(@RequestBody StudyVisit v){ return svc.createVisit(v); }
    @PutMapping("/{id}") public StudyVisit update(@PathVariable Long id, @RequestBody StudyVisit v){ return svc.updateVisit(id,v); }
}
