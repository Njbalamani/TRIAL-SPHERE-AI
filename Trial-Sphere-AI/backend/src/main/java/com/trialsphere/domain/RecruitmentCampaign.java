package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="recruitment_campaigns") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RecruitmentCampaign {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @ManyToOne @JoinColumn(name="site_id") private ResearchSite site;
 @Column(nullable=false) private String name;
 private String channel; private String status; // PLANNED,ACTIVE,PAUSED,COMPLETED
 private Integer targetEnrollments; @Builder.Default private Integer actualEnrollments=0;
 private LocalDate startDate; private LocalDate endDate;
 @Column(length=2000) private String notes;
 @Builder.Default private Instant createdAt=Instant.now();
}
