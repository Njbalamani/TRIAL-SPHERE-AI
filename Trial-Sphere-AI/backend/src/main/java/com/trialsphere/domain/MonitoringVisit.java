package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="monitoring_visits") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MonitoringVisit {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @ManyToOne @JoinColumn(name="site_id") private ResearchSite site;
 @Column(nullable=false) private String visitType; // ON_SITE,REMOTE
 private LocalDate scheduledDate; private LocalDate completedDate;
 private String monitorName; private String status; // PLANNED,COMPLETED,CANCELLED
 @Column(length=4000) private String findings;
 @Column(length=4000) private String followUpActions;
 @Builder.Default private Instant createdAt=Instant.now();
}
