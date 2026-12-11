
package com.trialsphere.controller;
import org.springframework.web.bind.annotation.*; import java.util.Map;
@RestController @RequestMapping("/api/public")
public class PublicController {
    @GetMapping("/info") public Map<String,Object> info(){
        return Map.of("name","TrialSphere AI","tagline","Clinical research operations and trial intelligence platform",
                "disclaimer","For research operations support only. Not a substitute for clinicians, ethics committees, or regulatory authorities.");
    }
}
