package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="quality_events") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QualityEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @ManyToOne @JoinColumn(name="site_id") private ResearchSite site;
 @Column(nullable=false) private String title;
 private String category; // CAPA,AUDIT_FINDING,QUALITY_ISSUE
 private String severity; private String status; // OPEN,IN_REVIEW,CLOSED
 @Column(length=4000) private String rootCause;
 @Column(length=4000) private String correctiveAction;
 @Column(length=4000) private String preventiveAction;
 private String ownerName; private LocalDate dueDate;
 @Builder.Default private Instant createdAt=Instant.now();
}
