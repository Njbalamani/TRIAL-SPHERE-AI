package com.trialsphere.controller;
import com.trialsphere.service.*; import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets; import java.util.*;
@RestController @RequestMapping("/api/reports")
public class ReportController {
    private final ClinicalService clinical; private final OperationsService ops; private final PlatformService platform;
    public ReportController(ClinicalService clinical, OperationsService ops, PlatformService platform){ this.clinical=clinical; this.ops=ops; this.platform=platform; }
    private ResponseEntity<byte[]> csv(String name, String content){
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename="+name)
            .contentType(new MediaType("text","csv", StandardCharsets.UTF_8))
            .body(content.getBytes(StandardCharsets.UTF_8));
    }
    private String esc(Object o){ String s=String.valueOf(o==null?"":o).replace("\"","\"\""); return "\""+s+"\""; }
    @GetMapping(value="/studies.csv", produces="text/csv")
    public ResponseEntity<byte[]> studies(){
        StringBuilder sb=new StringBuilder("id,code,title,phase,status,targetEnrollment,organization\n");
        clinical.listStudies().forEach(s-> sb.append(String.join(",", esc(s.getId()),esc(s.getCode()),esc(s.getTitle()),esc(s.getPhase()),esc(s.getStatus()),esc(s.getTargetEnrollment()),esc(s.getOrganization()==null?"":s.getOrganization().getName()))).append("\n"));
        return csv("studies-report.csv", sb.toString());
    }
    @GetMapping(value="/risks.csv", produces="text/csv")
    public ResponseEntity<byte[]> risks(@RequestParam(required=false) Long studyId){
        StringBuilder sb=new StringBuilder("id,study,riskType,severity,status,probability,impact,riskScore\n");
        ops.listRisks(studyId).forEach(r-> sb.append(String.join(",", esc(r.getId()),esc(r.getStudy()==null?"":r.getStudy().getCode()),esc(r.getRiskType()),esc(r.getSeverity()),esc(r.getStatus()),esc(r.getProbability()),esc(r.getImpact()),esc(r.getRiskScore()))).append("\n"));
        return csv("risk-report.csv", sb.toString());
    }
    @GetMapping(value="/queries.csv", produces="text/csv")
    public ResponseEntity<byte[]> queries(@RequestParam(required=false) Long studyId){
        StringBuilder sb=new StringBuilder("id,study,question,status,priority,assignedTo,createdAt\n");
        ops.listQueries(studyId).forEach(q-> sb.append(String.join(",", esc(q.getId()),esc(q.getStudy()==null?"":q.getStudy().getCode()),esc(q.getQuestion()),esc(q.getStatus()),esc(q.getPriority()),esc(q.getAssignedTo()),esc(q.getCreatedAt()))).append("\n"));
        return csv("data-queries-report.csv", sb.toString());
    }
    @GetMapping(value="/tmf.csv", produces="text/csv")
    public ResponseEntity<byte[]> tmf(@RequestParam(required=false) Long studyId){
        StringBuilder sb=new StringBuilder("id,study,artifactName,section,type,status,version,owner\n");
        platform.listTmf(studyId).forEach(t-> sb.append(String.join(",", esc(t.getId()),esc(t.getStudy()==null?"":t.getStudy().getCode()),esc(t.getArtifactName()),esc(t.getTmfSection()),esc(t.getArtifactType()),esc(t.getStatus()),esc(t.getVersionLabel()),esc(t.getOwnerName()))).append("\n"));
        return csv("tmf-report.csv", sb.toString());
    }
    @GetMapping(value="/submissions.csv", produces="text/csv")
    public ResponseEntity<byte[]> submissions(@RequestParam(required=false) Long studyId){
        StringBuilder sb=new StringBuilder("id,study,formId,status,submittedBy,reviewedBy,updatedAt\n");
        platform.listSubmissions(studyId).forEach(sv-> sb.append(String.join(",", esc(sv.getId()),esc(sv.getStudy()==null?"":sv.getStudy().getCode()),esc(sv.getForm()==null?"":sv.getForm().getId()),esc(sv.getStatus()),esc(sv.getSubmittedBy()),esc(sv.getReviewedBy()),esc(sv.getUpdatedAt()))).append("\n"));
        return csv("edc-submissions-report.csv", sb.toString());
    }
}
