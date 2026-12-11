package com.trialsphere.controller;
import com.trialsphere.domain.*; import com.trialsphere.service.PlatformService;
import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/platform")
public class PlatformController {
    private final PlatformService svc; public PlatformController(PlatformService svc){this.svc=svc;}
    @GetMapping("/network") public Map<String,Object> network(){ return svc.networkGraph(); }

    @GetMapping("/edc/forms") public List<CrfForm> forms(@RequestParam(required=false) Long studyId){ return svc.listForms(studyId); }
    @PostMapping("/edc/forms") public CrfForm saveForm(@RequestBody CrfForm f){ return svc.saveForm(f); }
    @GetMapping("/edc/fields") public List<CrfField> fields(@RequestParam(required=false) Long formId){ return svc.listFields(formId); }
    @PostMapping("/edc/fields") public CrfField saveField(@RequestBody CrfField f){ return svc.saveField(f); }
    @GetMapping("/edc/submissions") public List<CrfSubmission> submissions(@RequestParam(required=false) Long studyId){ return svc.listSubmissions(studyId); }
    @PostMapping("/edc/submissions") public CrfSubmission saveSubmission(@RequestBody CrfSubmission s){ return svc.saveSubmission(s); }
    @PostMapping("/edc/submissions/{id}/lock") public CrfSubmission lockSubmission(@PathVariable Long id){ return svc.lockSubmission(id); }
    @PostMapping("/edc/submissions/{id}/review") public CrfSubmission reviewSubmission(@PathVariable Long id, @RequestBody(required=false) java.util.Map<String,String> body){ body = body==null?java.util.Map.of():body; return svc.reviewSubmission(id, body.get("status"), body.get("note"), body.get("reviewer")); }
    @PostMapping("/edc/forms/{id}/publish") public CrfForm publishForm(@PathVariable Long id){ return svc.publishForm(id); }

    @GetMapping("/tmf") public List<TmfArtifact> tmf(@RequestParam(required=false) Long studyId){ return svc.listTmf(studyId); }
    @GetMapping("/tmf/completeness") public java.util.Map<String,Object> tmfCompleteness(@RequestParam(required=false) Long studyId){ return svc.tmfCompleteness(studyId); }
    @PostMapping("/tmf") public TmfArtifact saveTmf(@RequestBody TmfArtifact t){ return svc.saveTmf(t); }

    @GetMapping("/monitoring") public List<MonitoringVisit> monitoring(@RequestParam(required=false) Long studyId){ return svc.listMonitoring(studyId); }
    @PostMapping("/monitoring") public MonitoringVisit saveMonitoring(@RequestBody MonitoringVisit m){ return svc.saveMonitoring(m); }

    @GetMapping("/contracts") public List<ContractRecord> contracts(@RequestParam(required=false) Long studyId){ return svc.listContracts(studyId); }
    @PostMapping("/contracts") public ContractRecord saveContract(@RequestBody ContractRecord c){ return svc.saveContract(c); }

    @GetMapping("/questionnaires") public List<Questionnaire> questionnaires(@RequestParam(required=false) Long studyId){ return svc.listQuestionnaires(studyId); }
    @PostMapping("/questionnaires") public Questionnaire saveQuestionnaire(@RequestBody Questionnaire q){ return svc.saveQuestionnaire(q); }
    @GetMapping("/questionnaire-responses") public List<QuestionnaireResponse> responses(@RequestParam(required=false) Long questionnaireId){ return svc.listResponses(questionnaireId); }
    @PostMapping("/questionnaire-responses") public QuestionnaireResponse saveResponse(@RequestBody QuestionnaireResponse r){ return svc.saveResponse(r); }

    @GetMapping("/reconciliation") public List<ReconciliationCase> reconciliation(@RequestParam(required=false) Long studyId){ return svc.listReconciliation(studyId); }
    @PostMapping("/reconciliation") public ReconciliationCase saveReconciliation(@RequestBody ReconciliationCase r){ return svc.saveReconciliation(r); }

    @GetMapping("/resources") public List<ResourceAllocation> resources(@RequestParam(required=false) Long studyId){ return svc.listResources(studyId); }
    @PostMapping("/resources") public ResourceAllocation saveResource(@RequestBody ResourceAllocation r){ return svc.saveResource(r); }
}
