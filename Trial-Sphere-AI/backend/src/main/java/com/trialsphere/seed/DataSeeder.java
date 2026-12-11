package com.trialsphere.seed;
import com.trialsphere.domain.AdverseEvent;
import com.trialsphere.domain.Investigator;
import com.trialsphere.domain.Participant;
import com.trialsphere.domain.ProtocolDeviation;
import com.trialsphere.domain.ResearchOrganization;
import com.trialsphere.domain.ResearchSite;
import com.trialsphere.domain.ResearchStudy;
import com.trialsphere.domain.RoleName;
import com.trialsphere.domain.StudyProtocol;
import com.trialsphere.domain.StudyVisit;
import com.trialsphere.domain.TrialMilestone;
import com.trialsphere.domain.DocumentRecord;
import com.trialsphere.domain.User; import com.trialsphere.repository.*; import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.*; import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.*; import java.util.Set;
@Configuration
public class DataSeeder {
    @Bean CommandLineRunner seed(RoleRepository roleRepo, UserRepository userRepo, PasswordEncoder encoder,
                                  ResearchOrganizationRepository orgRepo, ResearchStudyRepository studyRepo,
                                  ResearchSiteRepository siteRepo, InvestigatorRepository invRepo, ParticipantRepository partRepo,
                                  TrialMilestoneRepository msRepo, StudyVisitRepository visitRepo, AdverseEventRepository aeRepo,
                                  ProtocolDeviationRepository pdRepo, DocumentRecordRepository docRepo, StudyProtocolRepository protocolRepo){
        return args -> {
            for (RoleName rn : RoleName.values()) roleRepo.findByName(rn).orElseGet(() -> roleRepo.save(com.trialsphere.domain.Role.builder().name(rn).build()));
            ResearchOrganization org = orgRepo.findAll().stream().filter(o->"Nova Research Group".equals(o.getName())).findFirst().orElse(null);
            if (org == null){
                org = orgRepo.save(ResearchOrganization.builder().name("Nova Research Group").type("CRO").country("USA").contactEmail("contact@novaresearch.example").status("ACTIVE").build());
            }
            if (userRepo.count() == 0){
                com.trialsphere.domain.Role admin = roleRepo.findByName(RoleName.ADMIN).orElseThrow();
                com.trialsphere.domain.Role manager = roleRepo.findByName(RoleName.STUDY_MANAGER).orElseThrow();
                userRepo.save(User.builder().email("admin@trialsphere.ai").passwordHash(encoder.encode("Admin@123")).fullName("Avery Kim").organizationName("Nova Research Group").organization(org).roles(Set.of(admin)).enabled(true).build());
                userRepo.save(User.builder().email("manager@trialsphere.ai").passwordHash(encoder.encode("Manager@123")).fullName("Dr. Lina Park").organizationName("Nova Research Group").organization(org).roles(Set.of(manager)).enabled(true).build());
            } else {
                for (User u : userRepo.findAll()) { if (u.getOrganization()==null && "Nova Research Group".equals(u.getOrganizationName())) { u.setOrganization(org); userRepo.save(u); } }
            }
            if (studyRepo.count() == 0){
                ResearchStudy s1 = studyRepo.save(ResearchStudy.builder().code("TS-ONC-101").title("Aurora Solid Tumor Response Study").objective("Evaluate operational and safety signal workflows in a Phase II oncology study.").phase("II").therapeuticArea("Oncology").status("RECRUITING").startDate(LocalDate.now().minusMonths(4)).endDate(LocalDate.now().plusMonths(10)).targetEnrollment(120).organization(org).build());
                ResearchStudy s2 = studyRepo.save(ResearchStudy.builder().code("TS-CARD-204").title("Helios Cardiometabolic Outcomes Study").objective("Assess cardiometabolic outcomes and visit adherence operations.").phase("III").therapeuticArea("Cardiology").status("ACTIVE").startDate(LocalDate.now().minusMonths(9)).endDate(LocalDate.now().plusMonths(8)).targetEnrollment(200).organization(org).build());
                protocolRepo.save(StudyProtocol.builder().study(s1).version("1.2").title("Aurora Protocol").summary("Operational protocol for Aurora study.").status("ACTIVE").effectiveDate(LocalDate.now().minusMonths(3)).build());
                protocolRepo.save(StudyProtocol.builder().study(s2).version("2.0").title("Helios Protocol").summary("Operational protocol for Helios study.").status("ACTIVE").effectiveDate(LocalDate.now().minusMonths(6)).build());
                ResearchSite site1 = siteRepo.save(ResearchSite.builder().name("Boston Research Center").city("Boston").country("USA").status("ACTIVE").contactEmail("boston@novaresearch.example").organization(org).build());
                ResearchSite site2 = siteRepo.save(ResearchSite.builder().name("Seoul Clinical Institute").city("Seoul").country("Korea").status("ACTIVE").contactEmail("seoul@novaresearch.example").organization(org).build());
                invRepo.save(Investigator.builder().fullName("Dr. Mina Cho").email("mina.cho@novaresearch.example").specialty("Oncology").role("Principal Investigator").status("ACTIVE").site(site1).build());
                invRepo.save(Investigator.builder().fullName("Dr. James Patel").email("james.patel@novaresearch.example").specialty("Cardiology").role("Principal Investigator").status("ACTIVE").site(site2).build());
                for (int i=1;i<=12;i++){
                    Participant p = partRepo.save(Participant.builder().participantCode("TS101-"+String.format("%03d",i)).age(30+i).sex(i%2==0?"F":"M").status(i<8?"ENROLLED":(i<10?"SCREENING":"ACTIVE")).enrollmentDate(LocalDate.now().minusDays(i*7L)).study(s1).site(site1).build());
                    visitRepo.save(StudyVisit.builder().participant(p).study(s1).visitName("Baseline").scheduledDate(LocalDate.now().minusDays(i*7L)).completedDate(LocalDate.now().minusDays(i*7L)).status("COMPLETED").notes("Baseline completed.").build());
                    if (i%3==0) visitRepo.save(StudyVisit.builder().participant(p).study(s1).visitName("Week 4").scheduledDate(LocalDate.now().plusDays(i)).status("SCHEDULED").notes("Upcoming").build());
                }
                for (int i=1;i<=8;i++){
                    Participant p = partRepo.save(Participant.builder().participantCode("TS204-"+String.format("%03d",i)).age(40+i).sex(i%2==0?"M":"F").status("ACTIVE").enrollmentDate(LocalDate.now().minusDays(i*10L)).study(s2).site(site2).build());
                    visitRepo.save(StudyVisit.builder().participant(p).study(s2).visitName("Baseline").scheduledDate(LocalDate.now().minusDays(i*10L)).completedDate(LocalDate.now().minusDays(i*10L)).status("COMPLETED").notes("Completed").build());
                }
                msRepo.save(TrialMilestone.builder().study(s1).name("First Patient In").plannedDate(LocalDate.now().minusMonths(3)).completedDate(LocalDate.now().minusMonths(3)).status("COMPLETED").notes("Achieved").build());
                msRepo.save(TrialMilestone.builder().study(s1).name("Enrollment 50%").plannedDate(LocalDate.now().plusDays(20)).status("IN_PROGRESS").notes("Tracking").build());
                msRepo.save(TrialMilestone.builder().study(s2).name("Interim Data Review").plannedDate(LocalDate.now().plusMonths(1)).status("PLANNED").notes("Scheduled").build());
                aeRepo.save(AdverseEvent.builder().participant(partRepo.findByStudyId(s1.getId()).get(0)).study(s1).severity("MILD").status("OPEN").description("Headache reported post-visit (synthetic record).").onsetDate(LocalDate.now().minusDays(5)).reportedBy("Coordinator").build());
                pdRepo.save(ProtocolDeviation.builder().study(s1).site(site1).category("Visit Window").description("Visit occurred outside planned window (synthetic).").severity("MINOR").status("REVIEWED").occurredDate(LocalDate.now().minusDays(12)).reportedBy("Monitor").build());
                docRepo.save(DocumentRecord.builder().study(s1).name("Aurora Protocol v1.2").category("PROTOCOL").version("1.2").notes("Seed metadata record").uploadedBy("system").build());
            }
        };
    }
}
