package com.trialsphere.service;
import com.trialsphere.domain.*; import com.trialsphere.exception.*; import com.trialsphere.repository.*;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.time.*; import java.util.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
@Service @Transactional
public class PlatformService {
    private final ResearchStudyRepository studyRepo; private final ResearchSiteRepository siteRepo; private final ParticipantRepository participantRepo; private final StudyVisitRepository visitRepo;
    private final CrfFormRepository formRepo; private final CrfFieldRepository fieldRepo; private final CrfSubmissionRepository subRepo;
    private final TmfArtifactRepository tmfRepo; private final MonitoringVisitRepository monRepo; private final ContractRecordRepository contractRepo;
    private final QuestionnaireRepository qRepo; private final QuestionnaireResponseRepository qrRepo;
    private final ReconciliationCaseRepository recRepo; private final ResourceAllocationRepository resRepo;
    private final AuditService audit;
    private final com.trialsphere.repository.UserRepository userRepo;
    public PlatformService(ResearchStudyRepository studyRepo, ResearchSiteRepository siteRepo, ParticipantRepository participantRepo, StudyVisitRepository visitRepo, CrfFormRepository formRepo, CrfFieldRepository fieldRepo, CrfSubmissionRepository subRepo, TmfArtifactRepository tmfRepo, MonitoringVisitRepository monRepo, ContractRecordRepository contractRepo, QuestionnaireRepository qRepo, QuestionnaireResponseRepository qrRepo, ReconciliationCaseRepository recRepo, ResourceAllocationRepository resRepo, AuditService audit, com.trialsphere.repository.UserRepository userRepo){
        this.studyRepo=studyRepo; this.siteRepo=siteRepo; this.participantRepo=participantRepo; this.visitRepo=visitRepo; this.formRepo=formRepo; this.fieldRepo=fieldRepo; this.subRepo=subRepo; this.tmfRepo=tmfRepo; this.monRepo=monRepo; this.contractRepo=contractRepo; this.qRepo=qRepo; this.qrRepo=qrRepo; this.recRepo=recRepo; this.resRepo=resRepo; this.audit=audit; this.userRepo=userRepo;
    }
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


    // EDC
    public List<CrfForm> listForms(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?formRepo.findAll():formRepo.findByStudyId(studyId), CrfForm::getStudy); }
    public CrfForm saveForm(CrfForm f){ if(f.getName()==null||f.getName().isBlank()) throw new BadRequestException("Form name required"); if(f.getStudy()!=null&&f.getStudy().getId()!=null) { f.setStudy(study(f.getStudy().getId())); enforceStudyOrg(f.getStudy()); } if(f.getStatus()==null) f.setStatus("DRAFT"); if(f.getVersionLabel()==null) f.setVersionLabel("v1"); CrfForm out=formRepo.save(f); audit.log("UPSERT","CrfForm",String.valueOf(out.getId()),"Saved CRF form"); return out; }
    public List<CrfField> listFields(Long formId){ return formId==null?fieldRepo.findAll():fieldRepo.findByFormIdOrderBySortOrderAsc(formId); }
    public CrfField saveField(CrfField f){ if(f.getForm()==null||f.getForm().getId()==null) throw new BadRequestException("form.id required"); f.setForm(formRepo.findById(f.getForm().getId()).orElseThrow(()->new NotFoundException("Form not found"))); if(f.getLabel()==null||f.getLabel().isBlank()) throw new BadRequestException("Field label required"); if(f.getFieldKey()==null||f.getFieldKey().isBlank()) f.setFieldKey(f.getLabel().toLowerCase().replaceAll("[^a-z0-9]+","_")); if(f.getFieldType()==null) f.setFieldType("TEXT"); CrfField out=fieldRepo.save(f); audit.log("UPSERT","CrfField",String.valueOf(out.getId()),"Saved CRF field"); return out; }
    public List<CrfSubmission> listSubmissions(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?subRepo.findAll():subRepo.findByStudyId(studyId), CrfSubmission::getStudy); }
    public CrfSubmission saveSubmission(CrfSubmission s){ if(s.getForm()==null||s.getForm().getId()==null) throw new BadRequestException("form.id required"); s.setForm(formRepo.findById(s.getForm().getId()).orElseThrow(()->new NotFoundException("Form not found"))); if(s.getStudy()!=null&&s.getStudy().getId()!=null) { s.setStudy(study(s.getStudy().getId())); enforceStudyOrg(s.getStudy()); } if(s.getParticipant()!=null&&s.getParticipant().getId()!=null) { s.setParticipant(participant(s.getParticipant().getId())); if(s.getParticipant().getStudy()!=null) enforceStudyOrg(s.getParticipant().getStudy()); } if(s.getVisit()!=null&&s.getVisit().getId()!=null) { s.setVisit(visit(s.getVisit().getId())); } if(s.getStatus()==null) s.setStatus("DRAFT"); if(s.getId()!=null){ CrfSubmission existing=subRepo.findById(s.getId()).orElseThrow(()->new NotFoundException("Submission not found")); enforceStudyOrg(existing.getStudy()); if("LOCKED".equalsIgnoreCase(existing.getStatus())) throw new BadRequestException("Locked submission cannot be modified"); }
        validateSubmissionData(s);
        s.setUpdatedAt(Instant.now()); CrfSubmission out=subRepo.save(s); audit.log("UPSERT","CrfSubmission",String.valueOf(out.getId()),"Saved CRF submission"); return out; }
    private void validateSubmissionData(CrfSubmission s){
        List<CrfField> fields = fieldRepo.findByFormIdOrderBySortOrderAsc(s.getForm().getId());
        if(fields.isEmpty()) return;
        java.util.Map<String,Object> data = new java.util.HashMap<>();
        if(s.getDataJson()!=null && !s.getDataJson().isBlank()){
            try { data = new com.fasterxml.jackson.databind.ObjectMapper().readValue(s.getDataJson(), new com.fasterxml.jackson.core.type.TypeReference<java.util.Map<String,Object>>(){}); }
            catch(Exception e){ throw new BadRequestException("dataJson must be valid JSON object"); }
        }
        for(CrfField f: fields){
            Object v = data.get(f.getFieldKey());
            boolean missing = v==null || String.valueOf(v).isBlank();
            if(f.isRequiredField() && missing) throw new BadRequestException("Missing required field: "+f.getLabel());
            if(!missing && "NUMBER".equalsIgnoreCase(f.getFieldType())){
                try { Double.parseDouble(String.valueOf(v)); } catch(Exception e){ throw new BadRequestException("Field must be numeric: "+f.getLabel()); }
            }
            if(!missing && "DATE".equalsIgnoreCase(f.getFieldType())){
                try { java.time.LocalDate.parse(String.valueOf(v)); } catch(Exception e){ throw new BadRequestException("Field must be ISO date (YYYY-MM-DD): "+f.getLabel()); }
            }
            if(!missing && "SELECT".equalsIgnoreCase(f.getFieldType()) && f.getOptionsCsv()!=null && !f.getOptionsCsv().isBlank()){
                var allowed = java.util.Arrays.stream(f.getOptionsCsv().split(",")).map(String::trim).filter(x->!x.isEmpty()).toList();
                if(!allowed.isEmpty() && !allowed.contains(String.valueOf(v))) throw new BadRequestException("Invalid option for "+f.getLabel());
            }
        }
    }
    public CrfSubmission lockSubmission(Long id){ CrfSubmission s=subRepo.findById(id).orElseThrow(()->new NotFoundException("Submission not found")); enforceStudyOrg(s.getStudy()); s.setStatus("LOCKED"); s.setUpdatedAt(Instant.now()); CrfSubmission out=subRepo.save(s); audit.log("LOCK","CrfSubmission",String.valueOf(out.getId()),"Locked CRF submission"); return out; }
    public CrfSubmission reviewSubmission(Long id, String status, String note, String reviewer){ CrfSubmission s=subRepo.findById(id).orElseThrow(()->new NotFoundException("Submission not found")); enforceStudyOrg(s.getStudy()); if("LOCKED".equalsIgnoreCase(s.getStatus())) throw new BadRequestException("Locked submission cannot be reviewed"); String st = (status==null||status.isBlank())?"REVIEWED":status.toUpperCase(); if(!java.util.List.of("REVIEWED","QUERIED","SUBMITTED").contains(st)) throw new BadRequestException("Unsupported review status"); s.setStatus(st); s.setReviewNote(note); s.setReviewedBy(reviewer); s.setReviewedAt(Instant.now()); s.setUpdatedAt(Instant.now()); CrfSubmission out=subRepo.save(s); audit.log("REVIEW","CrfSubmission",String.valueOf(out.getId()),"Reviewed CRF submission: "+st); return out; }
    public CrfForm publishForm(Long id){ CrfForm f=formRepo.findById(id).orElseThrow(()->new NotFoundException("Form not found")); enforceStudyOrg(f.getStudy()); f.setStatus("PUBLISHED"); f.setPublishedAt(Instant.now()); CrfForm out=formRepo.save(f); audit.log("PUBLISH","CrfForm",String.valueOf(out.getId()),"Published CRF form"); return out; }

    // eTMF
    public List<TmfArtifact> listTmf(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?tmfRepo.findAll():tmfRepo.findByStudyId(studyId), TmfArtifact::getStudy); }
    public TmfArtifact saveTmf(TmfArtifact t){ if(t.getArtifactName()==null||t.getArtifactName().isBlank()) throw new BadRequestException("Artifact name required"); if(t.getStudy()!=null&&t.getStudy().getId()!=null) { t.setStudy(study(t.getStudy().getId())); enforceStudyOrg(t.getStudy()); } if(t.getSite()!=null&&t.getSite().getId()!=null) { t.setSite(site(t.getSite().getId())); enforceSiteOrg(t.getSite()); } if(t.getStatus()==null) t.setStatus("DRAFT"); TmfArtifact out=tmfRepo.save(t); audit.log("UPSERT","TmfArtifact",String.valueOf(out.getId()),"Saved TMF artifact"); return out; }
    public Map<String,Object> tmfCompleteness(Long studyId){ List<TmfArtifact> items=listTmf(studyId); long total=items.size(); long approved=items.stream().filter(i->"APPROVED".equalsIgnoreCase(i.getStatus())).count(); long missing=items.stream().filter(i->"MISSING".equalsIgnoreCase(i.getStatus())).count(); long expired=items.stream().filter(i->"EXPIRED".equalsIgnoreCase(i.getStatus()) || (i.getExpiryDate()!=null && i.getExpiryDate().isBefore(java.time.LocalDate.now()))).count(); double pct = total==0?100.0: Math.round((approved*1000.0/total))/10.0; return Map.of("total",total,"approved",approved,"missing",missing,"expired",expired,"completenessPercent",pct); }

    // Monitoring
    public List<MonitoringVisit> listMonitoring(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?monRepo.findAll():monRepo.findByStudyId(studyId), MonitoringVisit::getStudy); }
    public MonitoringVisit saveMonitoring(MonitoringVisit m){ if(m.getVisitType()==null||m.getVisitType().isBlank()) throw new BadRequestException("Visit type required"); if(m.getStudy()!=null&&m.getStudy().getId()!=null) { m.setStudy(study(m.getStudy().getId())); enforceStudyOrg(m.getStudy()); } if(m.getSite()!=null&&m.getSite().getId()!=null) { m.setSite(site(m.getSite().getId())); enforceSiteOrg(m.getSite()); } if(m.getStatus()==null) m.setStatus("PLANNED"); MonitoringVisit out=monRepo.save(m); audit.log("UPSERT","MonitoringVisit",String.valueOf(out.getId()),"Saved monitoring visit"); return out; }

    // Contracts
    public List<ContractRecord> listContracts(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?contractRepo.findAll():contractRepo.findByStudyId(studyId), ContractRecord::getStudy); }
    public ContractRecord saveContract(ContractRecord c){ if(c.getContractType()==null||c.getPartyName()==null) throw new BadRequestException("Contract type and party required"); if(c.getStudy()!=null&&c.getStudy().getId()!=null) { c.setStudy(study(c.getStudy().getId())); enforceStudyOrg(c.getStudy()); } if(c.getSite()!=null&&c.getSite().getId()!=null) { c.setSite(site(c.getSite().getId())); enforceSiteOrg(c.getSite()); } if(c.getStatus()==null) c.setStatus("DRAFT"); if(c.getCurrency()==null) c.setCurrency("USD"); ContractRecord out=contractRepo.save(c); audit.log("UPSERT","ContractRecord",String.valueOf(out.getId()),"Saved contract"); return out; }

    // PRO / Questionnaires
    public List<Questionnaire> listQuestionnaires(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?qRepo.findAll():qRepo.findByStudyId(studyId), Questionnaire::getStudy); }
    public Questionnaire saveQuestionnaire(Questionnaire q){ if(q.getTitle()==null||q.getTitle().isBlank()) throw new BadRequestException("Title required"); if(q.getStudy()!=null&&q.getStudy().getId()!=null) { q.setStudy(study(q.getStudy().getId())); enforceStudyOrg(q.getStudy()); } if(q.getStatus()==null) q.setStatus("DRAFT"); Questionnaire out=qRepo.save(q); audit.log("UPSERT","Questionnaire",String.valueOf(out.getId()),"Saved questionnaire"); return out; }
    public List<QuestionnaireResponse> listResponses(Long questionnaireId){ return questionnaireId==null?qrRepo.findAll():qrRepo.findByQuestionnaireId(questionnaireId); }
    public QuestionnaireResponse saveResponse(QuestionnaireResponse r){ if(r.getQuestionnaire()==null||r.getQuestionnaire().getId()==null) throw new BadRequestException("questionnaire.id required"); r.setQuestionnaire(qRepo.findById(r.getQuestionnaire().getId()).orElseThrow(()->new NotFoundException("Questionnaire not found"))); if(r.getParticipant()!=null&&r.getParticipant().getId()!=null) { r.setParticipant(participant(r.getParticipant().getId())); if(r.getParticipant().getStudy()!=null) enforceStudyOrg(r.getParticipant().getStudy()); } if(r.getStatus()==null) r.setStatus("SUBMITTED"); QuestionnaireResponse out=qrRepo.save(r); audit.log("UPSERT","QuestionnaireResponse",String.valueOf(out.getId()),"Saved questionnaire response"); return out; }

    // Reconciliation
    public List<ReconciliationCase> listReconciliation(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?recRepo.findAll():recRepo.findByStudyId(studyId), ReconciliationCase::getStudy); }
    public ReconciliationCase saveReconciliation(ReconciliationCase r){ if(r.getSourceA()==null||r.getSourceB()==null) throw new BadRequestException("Source A and B required"); if(r.getStudy()!=null&&r.getStudy().getId()!=null) { r.setStudy(study(r.getStudy().getId())); enforceStudyOrg(r.getStudy()); } if(r.getStatus()==null) r.setStatus("OPEN"); ReconciliationCase out=recRepo.save(r); audit.log("UPSERT","ReconciliationCase",String.valueOf(out.getId()),"Saved reconciliation case"); return out; }

    // Resource planning
    public List<ResourceAllocation> listResources(Long studyId){ enforceStudyId(studyId); return filterByStudy(studyId==null?resRepo.findAll():resRepo.findByStudyId(studyId), ResourceAllocation::getStudy); }
    public ResourceAllocation saveResource(ResourceAllocation r){ if(r.getResourceName()==null||r.getResourceName().isBlank()) throw new BadRequestException("Resource name required"); if(r.getStudy()!=null&&r.getStudy().getId()!=null) { r.setStudy(study(r.getStudy().getId())); enforceStudyOrg(r.getStudy()); } if(r.getSite()!=null&&r.getSite().getId()!=null) { r.setSite(site(r.getSite().getId())); enforceSiteOrg(r.getSite()); } if(r.getStatus()==null) r.setStatus("PLANNED"); ResourceAllocation out=resRepo.save(r); audit.log("UPSERT","ResourceAllocation",String.valueOf(out.getId()),"Saved resource allocation"); return out; }

    public Map<String,Object> networkGraph(){
        List<ResearchStudy> studies = studyRepo.findAll().stream().filter(this::canSeeStudy).toList();
        User u=currentUser(); Long my=currentOrgId();
        List<ResearchSite> sites = siteRepo.findAll().stream().filter(x->u==null||isAdmin(u)||my==null||x.getOrganization()==null||Objects.equals(my,x.getOrganization().getId())).toList();
        List<Map<String,Object>> nodes = new ArrayList<>(); List<Map<String,Object>> links = new ArrayList<>();
        for(ResearchStudy s: studies){ nodes.add(Map.of("id","study-"+s.getId(),"type","study","label",s.getCode(),"status",String.valueOf(s.getStatus()))); }
        for(ResearchSite s: sites){ nodes.add(Map.of("id","site-"+s.getId(),"type","site","label",s.getName(),"country",String.valueOf(s.getCountry()))); }
        // connect sites to studies by shared organization when available, else connect all to first study as demo-safe relation
        for(ResearchSite site: sites){
            boolean linked=false;
            for(ResearchStudy st: studies){
                if(site.getOrganization()!=null && st.getOrganization()!=null && Objects.equals(site.getOrganization().getId(), st.getOrganization().getId())){
                    links.add(Map.of("source","site-"+site.getId(),"target","study-"+st.getId(),"type","org-match")); linked=true;
                }
            }
            if(!linked && !studies.isEmpty()) links.add(Map.of("source","site-"+site.getId(),"target","study-"+studies.get(0).getId(),"type","operational"));
        }
        return Map.of("nodes",nodes,"links",links,"generatedAt",Instant.now().toString());
    }
}
