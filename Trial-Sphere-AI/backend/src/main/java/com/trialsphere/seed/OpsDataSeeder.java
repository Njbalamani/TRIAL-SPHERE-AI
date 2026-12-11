package com.trialsphere.seed;
import com.trialsphere.domain.*; import com.trialsphere.repository.*;
import org.springframework.boot.CommandLineRunner; import org.springframework.stereotype.Component;
import java.math.BigDecimal; import java.time.LocalDate;
@Component
public class OpsDataSeeder implements CommandLineRunner {
    private final ResearchStudyRepository studyRepo; private final ResearchSiteRepository siteRepo; private final RecruitmentCampaignRepository campRepo;
    private final SupplyItemRepository supplyRepo; private final QualityEventRepository qualityRepo; private final RiskAssessmentRepository riskRepo;
    private final DataQueryRepository queryRepo; private final StudyBudgetRepository budgetRepo; private final CollaborationTaskRepository taskRepo;
    private final TrainingRecordRepository trainingRepo; private final IntegrationConfigRepository integRepo; private final WorkflowRuleRepository wfRepo; private final NotificationRepository noteRepo;
    public OpsDataSeeder(ResearchStudyRepository studyRepo, ResearchSiteRepository siteRepo, RecruitmentCampaignRepository campRepo, SupplyItemRepository supplyRepo, QualityEventRepository qualityRepo, RiskAssessmentRepository riskRepo, DataQueryRepository queryRepo, StudyBudgetRepository budgetRepo, CollaborationTaskRepository taskRepo, TrainingRecordRepository trainingRepo, IntegrationConfigRepository integRepo, WorkflowRuleRepository wfRepo, NotificationRepository noteRepo){
        this.studyRepo=studyRepo; this.siteRepo=siteRepo; this.campRepo=campRepo; this.supplyRepo=supplyRepo; this.qualityRepo=qualityRepo; this.riskRepo=riskRepo; this.queryRepo=queryRepo; this.budgetRepo=budgetRepo; this.taskRepo=taskRepo; this.trainingRepo=trainingRepo; this.integRepo=integRepo; this.wfRepo=wfRepo; this.noteRepo=noteRepo;
    }
    @Override public void run(String... args){
        if(campRepo.count()>0) return;
        ResearchStudy s = studyRepo.findAll().stream().findFirst().orElse(null);
        ResearchSite site = siteRepo.findAll().stream().findFirst().orElse(null);
        if(s==null) return;
        campRepo.save(RecruitmentCampaign.builder().study(s).site(site).name("Digital outreach wave").channel("DIGITAL").status("ACTIVE").targetEnrollments(40).actualEnrollments(18).startDate(LocalDate.now().minusDays(20)).notes("Synthetic demo campaign").build());
        supplyRepo.save(SupplyItem.builder().study(s).site(site).itemName("Investigational kit").lotNumber("LOT-TS-001").status("AVAILABLE").quantity(120).expiryDate(LocalDate.now().plusMonths(8)).storageCondition("2-8C").notes("Synthetic supply record").build());
        qualityRepo.save(QualityEvent.builder().study(s).site(site).title("Missing source signature").category("QUALITY_ISSUE").severity("MEDIUM").status("OPEN").rootCause("Workflow gap").correctiveAction("Retrain site staff").ownerName("QA Lead").dueDate(LocalDate.now().plusDays(14)).build());
        riskRepo.save(RiskAssessment.builder().study(s).site(site).riskType("Enrollment delay").severity("HIGH").status("MITIGATING").probability(4).impact(4).riskScore(16).mitigationPlan("Add backup site and outreach campaign").notes("Rule-based operational risk").build());
        queryRepo.save(DataQuery.builder().study(s).question("Please confirm visit date source.").status("OPEN").priority("MEDIUM").assignedTo("Data Manager").build());
        budgetRepo.save(StudyBudget.builder().study(s).site(site).category("Site startup").plannedAmount(new BigDecimal("25000")).actualAmount(new BigDecimal("18000")).currency("USD").status("APPROVED").notes("Demo budget").build());
        taskRepo.save(CollaborationTask.builder().study(s).title("Review screening backlog").description("Operational follow-up").assignedTo("Study Manager").priority("HIGH").status("OPEN").dueDate(LocalDate.now().plusDays(3)).build());
        trainingRepo.save(TrainingRecord.builder().organization(s.getOrganization()).staffName("Demo Coordinator").role("COORDINATOR").trainingName("GCP refresher").provider("Internal").status("COMPLETED").assignedDate(LocalDate.now().minusDays(30)).completedDate(LocalDate.now().minusDays(10)).expiryDate(LocalDate.now().plusMonths(11)).score(92).build());
        integRepo.save(IntegrationConfig.builder().organization(s.getOrganization()).providerName("Demo EDC Sandbox").integrationType("EDC").baseUrl("").status("CONFIGURED").configNote("Set base URL/credentials before connectivity test").build());
        wfRepo.save(WorkflowRule.builder().organization(s.getOrganization()).name("Escalate overdue milestones").triggerType("MILESTONE_OVERDUE").actionType("CREATE_TASK").conditionText("Milestone due date passed and not completed").active(true).build());
        wfRepo.save(WorkflowRule.builder().organization(s.getOrganization()).name("Notify open safety events").triggerType("SAFETY_EVENT").actionType("NOTIFY").conditionText("Adverse event status OPEN").active(true).build());
        noteRepo.save(Notification.builder().organization(s.getOrganization()).title("Demo environment ready").message("Synthetic operational workspace seeded.").severity("INFO").audienceRole("ADMIN").relatedEntity("System").relatedId("0").build());
    }
}
