
package com.trialsphere.service;
import org.springframework.beans.factory.annotation.Value; import org.springframework.http.*; import org.springframework.stereotype.Service; import org.springframework.web.client.RestTemplate;
import java.util.*;
@Service
public class AiIntegrationService {
    private final RestTemplate rest = new RestTemplate();
    private final String baseUrl;
    private final ClinicalService clinicalService;
    public AiIntegrationService(@Value("${app.ai.base-url:http://localhost:8001}") String baseUrl, ClinicalService clinicalService){ this.baseUrl = baseUrl; this.clinicalService = clinicalService; }
    public Map health(){
        try { return rest.getForObject(baseUrl + "/health", Map.class); }
        catch (Exception e){ return Map.of("status","unavailable","detail", e.getMessage()); }
    }
    public Map forecast(Long studyId){
        try {
            var studies = studyId==null ? clinicalService.listStudies() : List.of(clinicalService.getStudy(studyId));
            List<Map<String,Object>> payloadStudies = new ArrayList<>();
            for (var s : studies){
                var parts = clinicalService.listParticipants(s.getId());
                long enrolled = parts.stream().filter(p->"ENROLLED".equals(p.getStatus())||"ACTIVE".equals(p.getStatus())||"COMPLETED".equals(p.getStatus())).count();
                Map<String,Object> row = new LinkedHashMap<>();
                row.put("studyId", s.getId()); row.put("code", s.getCode()); row.put("targetEnrollment", s.getTargetEnrollment()==null?0:s.getTargetEnrollment());
                row.put("enrolled", enrolled); row.put("status", s.getStatus());
                row.put("startDate", s.getStartDate()==null?null:s.getStartDate().toString());
                row.put("endDate", s.getEndDate()==null?null:s.getEndDate().toString());
                payloadStudies.add(row);
            }
            HttpHeaders h = new HttpHeaders(); h.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String,Object>> req = new HttpEntity<>(Map.of("studies", payloadStudies), h);
            return rest.postForObject(baseUrl + "/predict/enrollment", req, Map.class);
        } catch (Exception e){
            return Map.of("status","error","message","AI service unavailable: "+e.getMessage());
        }
    }
    public Map dataQuality(Long studyId){
        try {
            var obs = clinicalService.listObservations(null);
            if (studyId != null) {
                var visitIds = clinicalService.listVisits(studyId, null).stream().map(v->v.getId()).collect(java.util.stream.Collectors.toSet());
                obs = obs.stream().filter(o->visitIds.contains(o.getVisit().getId())).toList();
            }
            List<Map<String,Object>> rows = new ArrayList<>();
            for (var o : obs){
                Map<String,Object> r = new LinkedHashMap<>();
                r.put("id", o.getId()); r.put("type", o.getObservationType()); r.put("valueText", o.getValueText()); r.put("flagged", o.isFlagged()); r.put("flagReason", o.getFlagReason());
                rows.add(r);
            }
            HttpHeaders h = new HttpHeaders(); h.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String,Object>> req = new HttpEntity<>(Map.of("observations", rows), h);
            return rest.postForObject(baseUrl + "/analyze/data-quality", req, Map.class);
        } catch (Exception e){
            return Map.of("status","error","message","AI service unavailable: "+e.getMessage());
        }
    }
    public Map classifyDocument(String name, String content){
        try {
            HttpHeaders h = new HttpHeaders(); h.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String,Object>> req = new HttpEntity<>(Map.of("name", name, "content", content==null?"":content), h);
            return rest.postForObject(baseUrl + "/analyze/document", req, Map.class);
        } catch (Exception e){
            return Map.of("status","error","message","AI service unavailable: "+e.getMessage());
        }
    }
    public Map feasibility(Map<String,Object> body){
        try { HttpHeaders h=new HttpHeaders(); h.setContentType(MediaType.APPLICATION_JSON); return rest.postForObject(baseUrl+"/predict/feasibility", new HttpEntity<>(body,h), Map.class); }
        catch(Exception e){ return Map.of("status","error","message","AI service unavailable: "+e.getMessage()); }
    }
    public Map operationalRisk(Map<String,Object> body){
        try { HttpHeaders h=new HttpHeaders(); h.setContentType(MediaType.APPLICATION_JSON); return rest.postForObject(baseUrl+"/predict/operational-risk", new HttpEntity<>(body,h), Map.class); }
        catch(Exception e){ return Map.of("status","error","message","AI service unavailable: "+e.getMessage()); }
    }
    public Map workload(Map<String,Object> body){
        try { HttpHeaders h=new HttpHeaders(); h.setContentType(MediaType.APPLICATION_JSON); return rest.postForObject(baseUrl+"/predict/workload", new HttpEntity<>(body,h), Map.class); }
        catch(Exception e){ return Map.of("status","error","message","AI service unavailable: "+e.getMessage()); }
    }
}
