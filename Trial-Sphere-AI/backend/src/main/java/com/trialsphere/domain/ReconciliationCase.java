package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="reconciliation_cases") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReconciliationCase {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @Column(nullable=false) private String sourceA;
 @Column(nullable=false) private String sourceB;
 @Column(length=2000) private String discrepancy;
 private String severity; private String status; // OPEN,IN_REVIEW,RESOLVED
 private String assignedTo;
 @Builder.Default private Instant createdAt=Instant.now();
 private Instant resolvedAt;
}
