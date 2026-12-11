
package com.trialsphere.controller;
import com.trialsphere.service.DashboardService; import org.springframework.web.bind.annotation.*; import java.util.Map;
@RestController @RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService svc; public DashboardController(DashboardService svc){this.svc=svc;}
    @GetMapping("/summary") public Map<String,Object> summary(){ return svc.summary(); }
}
