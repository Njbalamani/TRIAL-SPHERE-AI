package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="training_records") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TrainingRecord {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String staffName;
 private String role; private String trainingName; private String provider;
 private String status; // ASSIGNED,IN_PROGRESS,COMPLETED,EXPIRED
 private LocalDate assignedDate; private LocalDate completedDate; private LocalDate expiryDate;
 @Builder.Default private Integer score=0;
 @Column(length=2000) private String notes;
 @ManyToOne @JoinColumn(name="organization_id") private ResearchOrganization organization;
 @Builder.Default private Instant createdAt=Instant.now();
}
