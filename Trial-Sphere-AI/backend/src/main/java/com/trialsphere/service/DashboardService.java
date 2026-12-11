
package com.trialsphere.service;
import com.trialsphere.repository.*; import org.springframework.stereotype.Service;
import java.util.*; import java.util.stream.Collectors;
@Service
public class DashboardService {
    private final ResearchStudyRepository studyRepo; private final ParticipantRepository participantRepo;
    private final ResearchSiteRepository siteRepo; private final AdverseEventRepository aeRepo;
    private final ProtocolDeviationRepository devRepo; private final StudyVisitRepository visitRepo; private final TrialMilestoneRepository msRepo;
    public DashboardService(ResearchStudyRepository studyRepo, ParticipantRepository participantRepo, ResearchSiteRepository siteRepo, AdverseEventRepository aeRepo, ProtocolDeviationRepository devRepo, StudyVisitRepository visitRepo, TrialMilestoneRepository msRepo){
        this.studyRepo=studyRepo; this.participantRepo=participantRepo; this.siteRepo=siteRepo; this.aeRepo=aeRepo; this.devRepo=devRepo; this.visitRepo=visitRepo; this.msRepo=msRepo;
    }
    public Map<String,Object> summary(){
        var studies = studyRepo.findAll();
        long active = studies.stream().filter(s->"ACTIVE".equals(s.getStatus()) || "RECRUITING".equals(s.getStatus())).count();
        long recruiting = studies.stream().filter(s->"RECRUITING".equals(s.getStatus())).count();
        long participants = participantRepo.count();
        long enrolled = participantRepo.findAll().stream().filter(p->"ENROLLED".equals(p.getStatus())||"ACTIVE".equals(p.getStatus())).count();
        long sites = siteRepo.count();
        long openAe = aeRepo.findAll().stream().filter(a->!"RESOLVED".equals(a.getStatus())).count();
        long openDev = devRepo.findAll().stream().filter(d->!"CLOSED".equals(d.getStatus())).count();
        long upcomingVisits = visitRepo.findAll().stream().filter(v->"SCHEDULED".equals(v.getStatus())).count();
        long milestonesAtRisk = msRepo.findAll().stream().filter(m->"AT_RISK".equals(m.getStatus())||"IN_PROGRESS".equals(m.getStatus())).count();
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("totalStudies", studies.size()); m.put("activeStudies", active); m.put("recruitingStudies", recruiting);
        m.put("totalParticipants", participants); m.put("enrolledParticipants", enrolled);
        m.put("totalSites", sites); m.put("openAdverseEvents", openAe); m.put("openDeviations", openDev);
        m.put("upcomingVisits", upcomingVisits); m.put("milestonesAttention", milestonesAtRisk);
        // enrollment by study
        List<Map<String,Object>> enrollment = studies.stream().map(s->{
            Map<String,Object> row=new LinkedHashMap<>();
            row.put("studyCode", s.getCode()); row.put("title", s.getTitle());
            row.put("target", s.getTargetEnrollment()==null?0:s.getTargetEnrollment());
            row.put("enrolled", participantRepo.countByStudyId(s.getId()));
            row.put("status", s.getStatus());
            return row;
        }).collect(Collectors.toList());
        m.put("enrollmentByStudy", enrollment);
        // status breakdown
        Map<String, Long> status = studies.stream().collect(Collectors.groupingBy(s->s.getStatus()==null?"UNKNOWN":s.getStatus(), Collectors.counting()));
        m.put("statusBreakdown", status);
        return m;
    }
}
