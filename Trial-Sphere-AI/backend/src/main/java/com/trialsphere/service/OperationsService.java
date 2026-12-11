package com.trialsphere.service;
import com.trialsphere.domain.*; import com.trialsphere.exception.*; import com.trialsphere.repository.*;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.net.URI; import java.net.http.*; import java.time.*; import java.util.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
@Service @Transactional
public class OperationsService {
    private final ResearchStudyRepository studyRepo; private final ResearchSiteRepository siteRepo; private final ParticipantRepository participantRepo;
    private final RecruitmentCampaignRepository campRepo; private final SupplyItemRepository supplyRepo; private final QualityEventRepository qualityRepo;
    private final RiskAssessmentRepository riskRepo; private final DataQueryRepository queryRepo; private final StudyBudgetRepository budgetRepo;
    private final CollaborationTaskRepository taskRepo; private final TrainingRecordRepository trainingRepo; private final IntegrationConfigRepository integRepo;
    private final WorkflowRuleRepository wfRepo; private final NotificationRepository noteRepo; private final TrialMilestoneRepository msRepo;
    private final AdverseEventRepository aeRepo; private final ProtocolDeviationRepository devRepo; private final StudyVisitRepository visitRepo;
    private final DocumentRecordRepository docRepo; private final AuditService audit;
    private final com.trialsphere.repository.UserRepository userRepo;
    public OperationsService(ResearchStudyRepository studyRepo, ResearchSiteRepository siteRepo, ParticipantRepository participantRepo, RecruitmentCampaignRepository campRepo, SupplyItemRepository supplyRepo, QualityEventRepository qualityRepo, RiskAssessmentRepository riskRepo, DataQueryRepository queryRepo, StudyBudgetRepository budgetRepo, CollaborationTaskRepository taskRepo, TrainingRecordRepository trainingRepo, IntegrationConfigRepository integRepo, WorkflowRuleRepository wfRepo, NotificationRepository noteRepo, TrialMilestoneRepository msRepo, AdverseEventRepository aeRepo, ProtocolDeviationRepository devRepo, StudyVisitRepository visitRepo, DocumentRecordRepository docRepo, AuditService audit, com.trialsphere.repository.UserRepository userRepo){
        this.studyRepo=studyRepo; this.siteRepo=siteRepo; this.participantRepo=participantRepo; this.campRepo=campRepo; this.supplyRepo=supplyRepo; this.qualityRepo=qualityRepo; this.riskRepo=riskRepo; this.queryRepo=queryRepo; this.budgetRepo=budgetRepo; this.taskRepo=taskRepo; this.trainingRepo=trainingRepo; this.integRepo=integRepo; this.wfRepo=wfRepo; this.noteRepo=noteRepo; this.msRepo=msRepo; this.aeRepo=aeRepo; this.devRepo=devRepo; this.visitRepo=visitRepo; this.docRepo=docRepo; this.audit=audit; this.userRepo=userRepo; }
    private ResearchStudy study(Long id){ return studyRepo.findById(id).orElseThrow(()->new NotFoundException("Study not found")); }
    private ResearchSite site(Long id){ return siteRepo.findById(id).orElseThrow(()->new NotFoundException("Site not found")); }
    private Participant participant(Long id){ return participantRepo.findById(id).orElseThrow(()->new NotFoundException("Participant not found")); }
    private StudyVisit visit(Long id){ StudyVisit v=visitRepo.findById(id).orElseThrow(()->new NotFoundException("Visit not found")); enforceStudyOrg(v.getStudy()); return v; }
    private User currentUser(){ var a=SecurityContextHolder.getContext().getAuthentication(); if(a==null||!a.isAuthenticated()) return null; return userRepo.findByEmail(a.getName()).orElse(null); }
    private boolean isAdmin(User u){ return u!=null && u.getRoles().stream().anyMatch(r->"ADMIN".equals(r.getName().name())); }
    private Long currentOrgId(){ User u=currentUser(); return (u==null||u.getOrganization()==null)?null:u.getOrganization().getId(); }
    private void enforceStudyOrg(ResearchStudy s){ User u=currentUser(); if(u==null||isAdmin(u)) return; Long my=currentOrgId(); if(my!=null && s!=null && s.getOrganization()!=null && !Objects.equals(my,s.getOrganization().getId())) throw new AccessDeniedException("Access denied for this organization record"); }
    private void enforceStudyId(Long studyId){ if(studyId==null) return; enforceStudyOrg(study(studyId)); }
    private void enforceSiteOrg(ResearchSite s){ User u=currentUser(); if(u==null||isAdmin(u)) return; Long my=currentOrgId(); if(my!=null && s!=null && s.getOrganization()!=null && !Objects.equals(my,s.getOrganization().getId())) throw new AccessDeniedException("Access denied for this organization record"); }
    private boolean canSeeStudy(ResearchStudy s){ User u=currentUser(); if(u==null||isAdmin(u)) return true; Long my=currentOrgId(); return my==null || s==null || s.getOrganization()==null || Objects.equals(my,s.getOrganization().getId()); }
    private <T> List<T> filterByStudy(List<T> all, java.util.function.Function<T, ResearchStudy> fn){ return all.stream().filter(x->canSeeStudy(fn.apply(x))).toList(); }
    private void enforceOrgRecord(ResearchOrganization org){ User u=currentUser(); if(u==null||isAdmin(u)) return; Long my=currentOrgId(); if(my!=null && org!=null && !Objects.equals(my, org.getId())) throw new AccessDeniedException("Access denied for this organization record"); }
    private boolean canSeeOrg(ResearchOrganization org){ User u=currentUser(); if(u==null||isAdmin(u)) return true; Long my=currentOrgId(); return my==null || org==null || Objects.equals(my, org.getId()); }
    private ResearchOrganization currentOrg(){ User u=currentUser(); return u==null?null:u.getOrganization(); }



    public List<RecruitmentCampaign> listCampaigns(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?campRepo.findAll():campRepo.findByStudyId(studyId), RecruitmentCampaign::getStudy); }
    public RecruitmentCampaign saveCampaign(RecruitmentCampaign c){ if(c.getName()==null||c.getName().isBlank()) throw new BadRequestException("Campaign name required"); if(c.getStudy()!=null&&c.getStudy().getId()!=null) { c.setStudy(study(c.getStudy().getId())); enforceStudyOrg(c.getStudy()); } if(c.getSite()!=null&&c.getSite().getId()!=null) { c.setSite(site(c.getSite().getId())); enforceSiteOrg(c.getSite()); } if(c.getStatus()==null) c.setStatus("PLANNED"); RecruitmentCampaign s=campRepo.save(c); audit.log("UPSERT","RecruitmentCampaign",String.valueOf(s.getId()),"Saved campaign"); return s; }

    public List<SupplyItem> listSupplies(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?supplyRepo.findAll():supplyRepo.findByStudyId(studyId), SupplyItem::getStudy); }
    public SupplyItem saveSupply(SupplyItem s){ if(s.getItemName()==null||s.getItemName().isBlank()) throw new BadRequestException("Item name required"); if(s.getStudy()!=null&&s.getStudy().getId()!=null) { s.setStudy(study(s.getStudy().getId())); enforceStudyOrg(s.getStudy()); } if(s.getSite()!=null&&s.getSite().getId()!=null) { s.setSite(site(s.getSite().getId())); enforceSiteOrg(s.getSite()); } if(s.getStatus()==null) s.setStatus("AVAILABLE"); SupplyItem out=supplyRepo.save(s); audit.log("UPSERT","SupplyItem",String.valueOf(out.getId()),"Saved supply item"); return out; }

    public List<QualityEvent> listQuality(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?qualityRepo.findAll():qualityRepo.findByStudyId(studyId), QualityEvent::getStudy); }
    public QualityEvent saveQuality(QualityEvent q){ if(q.getTitle()==null||q.getTitle().isBlank()) throw new BadRequestException("Title required"); if(q.getStudy()!=null&&q.getStudy().getId()!=null) { q.setStudy(study(q.getStudy().getId())); enforceStudyOrg(q.getStudy()); } if(q.getSite()!=null&&q.getSite().getId()!=null) { q.setSite(site(q.getSite().getId())); enforceSiteOrg(q.getSite()); } if(q.getStatus()==null) q.setStatus("OPEN"); QualityEvent out=qualityRepo.save(q); audit.log("UPSERT","QualityEvent",String.valueOf(out.getId()),"Saved quality event"); return out; }

    public List<RiskAssessment> listRisks(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?riskRepo.findAll():riskRepo.findByStudyId(studyId), RiskAssessment::getStudy); }
    public RiskAssessment saveRisk(RiskAssessment r){ if(r.getRiskType()==null||r.getRiskType().isBlank()) throw new BadRequestException("Risk type required"); if(r.getStudy()!=null&&r.getStudy().getId()!=null) { r.setStudy(study(r.getStudy().getId())); enforceStudyOrg(r.getStudy()); } if(r.getSite()!=null&&r.getSite().getId()!=null) { r.setSite(site(r.getSite().getId())); enforceSiteOrg(r.getSite()); } if(r.getStatus()==null) r.setStatus("OPEN"); int p=r.getProbability()==null?1:r.getProbability(); int i=r.getImpact()==null?1:r.getImpact(); r.setRiskScore(Math.max(1,p)*Math.max(1,i)); RiskAssessment out=riskRepo.save(r); audit.log("UPSERT","RiskAssessment",String.valueOf(out.getId()),"Saved risk score="+out.getRiskScore()); return out; }

    public List<DataQuery> listQueries(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?queryRepo.findAll():queryRepo.findByStudyId(studyId), DataQuery::getStudy); }
    public DataQuery saveQuery(DataQuery q){ if(q.getQuestion()==null||q.getQuestion().isBlank()) throw new BadRequestException("Question required"); if(q.getStudy()!=null&&q.getStudy().getId()!=null) { q.setStudy(study(q.getStudy().getId())); enforceStudyOrg(q.getStudy()); } if(q.getParticipant()!=null&&q.getParticipant().getId()!=null) q.setParticipant(participant(q.getParticipant().getId())); if(q.getVisit()!=null&&q.getVisit().getId()!=null) q.setVisit(visit(q.getVisit().getId())); if(q.getStatus()==null) q.setStatus("OPEN"); if("CLOSED".equalsIgnoreCase(q.getStatus())||"ANSWERED".equalsIgnoreCase(q.getStatus())) q.setResolvedAt(Instant.now()); DataQuery out=queryRepo.save(q); audit.log("UPSERT","DataQuery",String.valueOf(out.getId()),"Saved data query"); return out; }

    public List<StudyBudget> listBudgets(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?budgetRepo.findAll():budgetRepo.findByStudyId(studyId), StudyBudget::getStudy); }
    public StudyBudget saveBudget(StudyBudget b){ if(b.getCategory()==null||b.getCategory().isBlank()) throw new BadRequestException("Category required"); if(b.getStudy()!=null&&b.getStudy().getId()!=null) { b.setStudy(study(b.getStudy().getId())); enforceStudyOrg(b.getStudy()); } if(b.getSite()!=null&&b.getSite().getId()!=null) { b.setSite(site(b.getSite().getId())); enforceSiteOrg(b.getSite()); } if(b.getCurrency()==null) b.setCurrency("USD"); if(b.getStatus()==null) b.setStatus("PLANNED"); StudyBudget out=budgetRepo.save(b); audit.log("UPSERT","StudyBudget",String.valueOf(out.getId()),"Saved budget item"); return out; }

    public List<CollaborationTask> listTasks(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?taskRepo.findAll():taskRepo.findByStudyId(studyId), CollaborationTask::getStudy); }
    public CollaborationTask saveTask(CollaborationTask t){ if(t.getTitle()==null||t.getTitle().isBlank()) throw new BadRequestException("Title required"); if(t.getStudy()!=null&&t.getStudy().getId()!=null) { t.setStudy(study(t.getStudy().getId())); enforceStudyOrg(t.getStudy()); } if(t.getStatus()==null) t.setStatus("OPEN"); CollaborationTask out=taskRepo.save(t); audit.log("UPSERT","CollaborationTask",String.valueOf(out.getId()),"Saved task"); return out; }

    public List<TrainingRecord> listTraining(){ return trainingRepo.findAll().stream().filter(t->canSeeOrg(t.getOrganization())).toList(); }
    public TrainingRecord saveTraining(TrainingRecord t){ if(t.getStaffName()==null||t.getStaffName().isBlank()) throw new BadRequestException("Staff name required"); if(t.getTrainingName()==null||t.getTrainingName().isBlank()) throw new BadRequestException("Training name required"); if(t.getOrganization()!=null && t.getOrganization().getId()!=null) enforceOrgRecord(t.getOrganization()); else t.setOrganization(currentOrg()); if(t.getStatus()==null) t.setStatus("ASSIGNED"); enforceOrgRecord(t.getOrganization()); TrainingRecord out=trainingRepo.save(t); audit.log("UPSERT","TrainingRecord",String.valueOf(out.getId()),"Saved training record"); return out; }

    public List<IntegrationConfig> listIntegrations(){ return integRepo.findAll().stream().filter(i->canSeeOrg(i.getOrganization())).toList(); }
    public IntegrationConfig saveIntegration(IntegrationConfig c){ if(c.getProviderName()==null||c.getProviderName().isBlank()) throw new BadRequestException("Provider name required"); if(c.getOrganization()!=null&&c.getOrganization().getId()!=null) enforceOrgRecord(c.getOrganization()); else c.setOrganization(currentOrg()); if(c.getStatus()==null) c.setStatus("CONFIGURED"); enforceOrgRecord(c.getOrganization()); IntegrationConfig out=integRepo.save(c); audit.log("UPSERT","IntegrationConfig",String.valueOf(out.getId()),"Saved integration config"); return out; }
    public IntegrationConfig testIntegration(Long id){
        IntegrationConfig c=integRepo.findById(id).orElseThrow(()->new NotFoundException("Integration not found"));
        enforceOrgRecord(c.getOrganization());
        c.setLastCheckedAt(Instant.now());
        if(c.getBaseUrl()==null || c.getBaseUrl().isBlank()){ c.setStatus("ERROR"); c.setLastCheckMessage("Missing base URL / credentials configuration"); return integRepo.save(c); }
        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(c.getBaseUrl())).timeout(Duration.ofSeconds(8)).method("HEAD", HttpRequest.BodyPublishers.noBody()).build();
            HttpResponse<Void> res = client.send(req, HttpResponse.BodyHandlers.discarding());
            c.setStatus(res.statusCode()<500 ? "CONNECTED" : "ERROR");
            c.setLastCheckMessage("HTTP " + res.statusCode());
        } catch (Exception e) {
            c.setStatus("ERROR"); c.setLastCheckMessage("Connection failed: " + e.getClass().getSimpleName());
        }
        IntegrationConfig out=integRepo.save(c); audit.log("TEST","IntegrationConfig",String.valueOf(out.getId()),out.getLastCheckMessage()); return out;
    }

    public List<WorkflowRule> listWorkflows(){ return wfRepo.findAll().stream().filter(w->canSeeOrg(w.getOrganization())).toList(); }
    public WorkflowRule saveWorkflow(WorkflowRule w){ if(w.getName()==null||w.getName().isBlank()) throw new BadRequestException("Workflow name required"); if(w.getOrganization()!=null&&w.getOrganization().getId()!=null) enforceOrgRecord(w.getOrganization()); else w.setOrganization(currentOrg()); enforceOrgRecord(w.getOrganization()); WorkflowRule out=wfRepo.save(w); audit.log("UPSERT","WorkflowRule",String.valueOf(out.getId()),"Saved workflow"); return out; }
    public Map<String,Object> runWorkflows(){
        List<WorkflowRule> rules = listWorkflows(); int fired=0; List<String> actions=new ArrayList<>();
        Instant now=Instant.now(); LocalDate today=LocalDate.now();
        for(WorkflowRule r: rules){ if(!r.isActive()) continue; String trig = r.getTriggerType()==null?"":r.getTriggerType();
            boolean match=false; String detail="";
            if(trig.equalsIgnoreCase("MILESTONE_OVERDUE")){
                long cnt = msRepo.findAll().stream().filter(m->canSeeStudy(m.getStudy()) && m.getPlannedDate()!=null && m.getCompletedDate()==null && m.getPlannedDate().isBefore(today) && !"COMPLETED".equalsIgnoreCase(m.getStatus())).count();
                match = cnt>0; detail = cnt+" overdue milestone(s)";
            } else if(trig.equalsIgnoreCase("QUERY_OPEN")){
                long cnt = queryRepo.findAll().stream().filter(q->canSeeStudy(q.getStudy()) && "OPEN".equalsIgnoreCase(q.getStatus())).count();
                match = cnt>0; detail = cnt+" open data query(ies)";
            } else if(trig.equalsIgnoreCase("SAFETY_EVENT")){
                long cnt = aeRepo.findAll().stream().filter(a->canSeeStudy(a.getStudy()) && "OPEN".equalsIgnoreCase(a.getStatus())).count();
                match = cnt>0; detail = cnt+" open safety event(s)";
            } else if(trig.equalsIgnoreCase("VISIT_PENDING")){
                long cnt = visitRepo.findAll().stream().filter(v->canSeeStudy(v.getStudy()) && "SCHEDULED".equalsIgnoreCase(v.getStatus()) && v.getScheduledDate()!=null && !v.getScheduledDate().isAfter(today)).count();
                match = cnt>0; detail = cnt+" pending/ due visit(s)";
            } else { match=false; detail="No runtime evaluator for trigger; rule recorded"; }
            r.setLastRunAt(now); r.setRunCount((r.getRunCount()==null?0:r.getRunCount())+1);
            if(match){ fired++; r.setLastResult("FIRED: "+detail); actions.add(r.getName()+": "+detail);
                noteRepo.save(Notification.builder().title("Workflow: "+r.getName()).message(detail+". Action: "+(r.getActionType()==null?"NOTIFY":r.getActionType())).severity("WARN").audienceRole("STUDY_MANAGER").relatedEntity("WorkflowRule").relatedId(String.valueOf(r.getId())).organization(r.getOrganization()).build());
                if("CREATE_TASK".equalsIgnoreCase(r.getActionType())){
                    taskRepo.save(CollaborationTask.builder().title("Auto task: "+r.getName()).description(detail).priority("HIGH").status("OPEN").dueDate(today.plusDays(2)).build());
                }
            } else { r.setLastResult("NO_MATCH: "+detail); }
            wfRepo.save(r);
        }
        audit.log("RUN","WorkflowEngine","0","Workflow run fired="+fired);
        return Map.of("executedAt", now.toString(), "rulesEvaluated", rules.size(), "rulesFired", fired, "actions", actions);
    }

    public List<Notification> listNotifications(){ return noteRepo.findAll().stream().filter(n->canSeeOrg(n.getOrganization())).sorted(Comparator.comparing(Notification::getCreatedAt).reversed()).limit(100).toList(); }
    public Notification markNotificationRead(Long id){ Notification n=noteRepo.findById(id).orElseThrow(()->new NotFoundException("Notification not found")); enforceOrgRecord(n.getOrganization()); n.setReadFlag(true); return noteRepo.save(n); }

    public Map<String,Object> intelligenceSummary(){
        Map<String,Object> m=new LinkedHashMap<>();
        m.put("studies", studyRepo.count()); m.put("sites", siteRepo.count()); m.put("participants", participantRepo.count());
        m.put("openQueries", queryRepo.findAll().stream().filter(q->"OPEN".equalsIgnoreCase(q.getStatus())).count());
        m.put("openRisks", riskRepo.findAll().stream().filter(r->!"CLOSED".equalsIgnoreCase(r.getStatus())).count());
        m.put("openQualityEvents", qualityRepo.findAll().stream().filter(q->!"CLOSED".equalsIgnoreCase(q.getStatus())).count());
        m.put("overdueMilestones", msRepo.findAll().stream().filter(x->x.getPlannedDate()!=null && x.getCompletedDate()==null && x.getPlannedDate().isBefore(LocalDate.now()) && !"COMPLETED".equalsIgnoreCase(x.getStatus())).count());
        m.put("openSafetyEvents", aeRepo.findAll().stream().filter(a->"OPEN".equalsIgnoreCase(a.getStatus())).count());
        m.put("openDeviations", devRepo.findAll().stream().filter(d->"OPEN".equalsIgnoreCase(d.getStatus())).count());
        m.put("supplyAlerts", supplyRepo.findAll().stream().filter(s->"EXPIRED".equalsIgnoreCase(s.getStatus()) || "QUARANTINED".equalsIgnoreCase(s.getStatus()) || (s.getExpiryDate()!=null && s.getExpiryDate().isBefore(LocalDate.now().plusDays(30)))).count());
        m.put("trainingExpired", trainingRepo.findAll().stream().filter(t->"EXPIRED".equalsIgnoreCase(t.getStatus()) || (t.getExpiryDate()!=null && t.getExpiryDate().isBefore(LocalDate.now()))).count());
        m.put("budgetPlanned", budgetRepo.findAll().stream().map(b->b.getPlannedAmount()==null?java.math.BigDecimal.ZERO:b.getPlannedAmount()).reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        m.put("budgetActual", budgetRepo.findAll().stream().map(b->b.getActualAmount()==null?java.math.BigDecimal.ZERO:b.getActualAmount()).reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        m.put("generatedAt", Instant.now().toString());
        return m;
    }
}
