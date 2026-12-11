
package com.trialsphere.controller;
import com.trialsphere.domain.*; import com.trialsphere.service.ClinicalService;
import org.springframework.web.bind.annotation.*; import java.util.*; 
@RestController @RequestMapping("/api/participants")
public class ParticipantController {
    private final ClinicalService svc; public ParticipantController(ClinicalService svc){this.svc=svc;}
    @GetMapping public List<Participant> list(@RequestParam(required=false) Long studyId){ return svc.listParticipants(studyId); }
    @PostMapping public Participant create(@RequestBody Participant p){ return svc.createParticipant(p); }
    @GetMapping("/{id}") public Participant get(@PathVariable Long id){ return svc.getParticipant(id); }
    @PatchMapping("/{id}/status") public Participant status(@PathVariable Long id, @RequestBody Map<String,String> body){ return svc.updateParticipantStatus(id, body.get("status")); }
    @GetMapping("/{id}/consents") public List<ConsentRecord> consents(@PathVariable Long id){ return svc.listConsents(id); }
    @PostMapping("/{id}/consents") public ConsentRecord addConsent(@PathVariable Long id, @RequestBody ConsentRecord c){ c.setParticipant(Participant.builder().id(id).build()); return svc.createConsent(c); }
    @GetMapping("/{id}/eligibility") public List<EligibilityAssessment> eligibility(@PathVariable Long id){ return svc.listEligibility(id); }
    @PostMapping("/{id}/eligibility") public EligibilityAssessment addEligibility(@PathVariable Long id, @RequestBody EligibilityAssessment e){ e.setParticipant(Participant.builder().id(id).build()); return svc.createEligibility(e); }
}
