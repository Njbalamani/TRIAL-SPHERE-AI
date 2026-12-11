package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="risk_assessments") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RiskAssessment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @ManyToOne @JoinColumn(name="site_id") private ResearchSite site;
 @Column(nullable=false) private String riskType;
 private String severity; private String status; // OPEN,MITIGATING,CLOSED
 @Builder.Default private Integer probability=1; @Builder.Default private Integer impact=1;
 @Builder.Default private Integer riskScore=1;
 @Column(length=4000) private String mitigationPlan;
 @Column(length=2000) private String notes;
 @Builder.Default private Instant createdAt=Instant.now();
}
