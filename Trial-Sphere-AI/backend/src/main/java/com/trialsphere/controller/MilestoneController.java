
package com.trialsphere.controller;
import com.trialsphere.domain.TrialMilestone; import com.trialsphere.service.ClinicalService;
import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/milestones")
public class MilestoneController {
    private final ClinicalService svc; public MilestoneController(ClinicalService svc){this.svc=svc;}
    @GetMapping public List<TrialMilestone> list(@RequestParam(required=false) Long studyId){ return svc.listMilestones(studyId); }
    @PostMapping public TrialMilestone create(@RequestBody TrialMilestone m){ return svc.createMilestone(m); }
}
