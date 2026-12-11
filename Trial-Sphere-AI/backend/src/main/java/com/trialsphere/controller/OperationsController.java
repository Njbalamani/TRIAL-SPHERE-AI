package com.trialsphere.controller;
import com.trialsphere.domain.*; import com.trialsphere.service.OperationsService;
import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/ops")
public class OperationsController {
    private final OperationsService svc; public OperationsController(OperationsService svc){this.svc=svc;}
    @GetMapping("/summary") public Map<String,Object> summary(){ return svc.intelligenceSummary(); }

    @GetMapping("/campaigns") public List<RecruitmentCampaign> campaigns(@RequestParam(required=false) Long studyId){ return svc.listCampaigns(studyId); }
    @PostMapping("/campaigns") public RecruitmentCampaign saveCampaign(@RequestBody RecruitmentCampaign c){ return svc.saveCampaign(c); }

    @GetMapping("/supplies") public List<SupplyItem> supplies(@RequestParam(required=false) Long studyId){ return svc.listSupplies(studyId); }
    @PostMapping("/supplies") public SupplyItem saveSupply(@RequestBody SupplyItem s){ return svc.saveSupply(s); }

    @GetMapping("/quality-events") public List<QualityEvent> quality(@RequestParam(required=false) Long studyId){ return svc.listQuality(studyId); }
    @PostMapping("/quality-events") public QualityEvent saveQuality(@RequestBody QualityEvent q){ return svc.saveQuality(q); }

    @GetMapping("/risks") public List<RiskAssessment> risks(@RequestParam(required=false) Long studyId){ return svc.listRisks(studyId); }
    @PostMapping("/risks") public RiskAssessment saveRisk(@RequestBody RiskAssessment r){ return svc.saveRisk(r); }

    @GetMapping("/queries") public List<DataQuery> queries(@RequestParam(required=false) Long studyId){ return svc.listQueries(studyId); }
    @PostMapping("/queries") public DataQuery saveQuery(@RequestBody DataQuery q){ return svc.saveQuery(q); }

    @GetMapping("/budgets") public List<StudyBudget> budgets(@RequestParam(required=false) Long studyId){ return svc.listBudgets(studyId); }
    @PostMapping("/budgets") public StudyBudget saveBudget(@RequestBody StudyBudget b){ return svc.saveBudget(b); }

    @GetMapping("/tasks") public List<CollaborationTask> tasks(@RequestParam(required=false) Long studyId){ return svc.listTasks(studyId); }
    @PostMapping("/tasks") public CollaborationTask saveTask(@RequestBody CollaborationTask t){ return svc.saveTask(t); }

    @GetMapping("/training") public List<TrainingRecord> training(){ return svc.listTraining(); }
    @PostMapping("/training") public TrainingRecord saveTraining(@RequestBody TrainingRecord t){ return svc.saveTraining(t); }

    @GetMapping("/integrations") public List<IntegrationConfig> integrations(){ return svc.listIntegrations(); }
    @PostMapping("/integrations") public IntegrationConfig saveIntegration(@RequestBody IntegrationConfig c){ return svc.saveIntegration(c); }
    @PostMapping("/integrations/{id}/test") public IntegrationConfig testIntegration(@PathVariable Long id){ return svc.testIntegration(id); }

    @GetMapping("/workflows") public List<WorkflowRule> workflows(){ return svc.listWorkflows(); }
    @PostMapping("/workflows") public WorkflowRule saveWorkflow(@RequestBody WorkflowRule w){ return svc.saveWorkflow(w); }
    @PostMapping("/workflows/run") public Map<String,Object> runWorkflows(){ return svc.runWorkflows(); }

    @GetMapping("/notifications") public List<Notification> notifications(){ return svc.listNotifications(); }
    @PostMapping("/notifications/{id}/read") public Notification markRead(@PathVariable Long id){ return svc.markNotificationRead(id); }
}
