
package com.trialsphere.controller;
import com.trialsphere.service.AiIntegrationService; import org.springframework.web.bind.annotation.*; import java.util.Map;
@RestController @RequestMapping("/api/ai")
public class AiController {
    private final AiIntegrationService svc; public AiController(AiIntegrationService svc){this.svc=svc;}
    @GetMapping("/health") public Map health(){ return svc.health(); }
    @PostMapping("/forecast") public Map forecast(@RequestParam(required=false) Long studyId){ return svc.forecast(studyId); }
    @PostMapping("/data-quality") public Map dq(@RequestParam(required=false) Long studyId){ return svc.dataQuality(studyId); }
    @PostMapping("/classify-document") public Map classify(@RequestBody Map<String,String> body){ return svc.classifyDocument(body.getOrDefault("name",""), body.getOrDefault("content","")); }
    @PostMapping("/feasibility") public Map feasibility(@RequestBody Map<String,Object> body){ return svc.feasibility(body); }
    @PostMapping("/operational-risk") public Map operationalRisk(@RequestBody Map<String,Object> body){ return svc.operationalRisk(body); }
    @PostMapping("/workload") public Map workload(@RequestBody Map<String,Object> body){ return svc.workload(body); }
}
