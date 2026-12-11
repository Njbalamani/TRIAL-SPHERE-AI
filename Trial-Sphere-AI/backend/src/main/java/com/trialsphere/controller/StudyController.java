
package com.trialsphere.controller;
import com.trialsphere.domain.*; import com.trialsphere.service.ClinicalService;
import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/studies")
public class StudyController {
    private final ClinicalService svc; public StudyController(ClinicalService svc){this.svc=svc;}
    @GetMapping public List<ResearchStudy> list(){ return svc.listStudies(); }
    @PostMapping public ResearchStudy create(@RequestBody ResearchStudy s){ return svc.createStudy(s); }
    @GetMapping("/{id}") public ResearchStudy get(@PathVariable Long id){ return svc.getStudy(id); }
    @PutMapping("/{id}") public ResearchStudy update(@PathVariable Long id, @RequestBody ResearchStudy s){ return svc.updateStudy(id,s); }
    @GetMapping("/{id}/milestones") public List<TrialMilestone> milestones(@PathVariable Long id){ return svc.listMilestones(id); }
    @PostMapping("/{id}/milestones") public TrialMilestone addMilestone(@PathVariable Long id, @RequestBody TrialMilestone m){ m.setStudy(ResearchStudy.builder().id(id).build()); return svc.createMilestone(m); }
    @GetMapping("/{id}/protocols") public List<StudyProtocol> protocols(@PathVariable Long id){ return svc.listProtocols(id); }
    @PostMapping("/{id}/protocols") public StudyProtocol addProtocol(@PathVariable Long id, @RequestBody StudyProtocol p){ p.setStudy(ResearchStudy.builder().id(id).build()); return svc.createProtocol(p); }
}
