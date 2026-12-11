package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="adverse_events") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AdverseEvent {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="participant_id") private Participant participant;
    @ManyToOne(optional=false) @JoinColumn(name="study_id") private ResearchStudy study;
    @Column(nullable=false) private String severity; // MILD/MODERATE/SEVERE
    @Column(nullable=false) private String status; // OPEN, UNDER_REVIEW, RESOLVED
    @Column(length=4000) private String description;
    private LocalDate onsetDate; private LocalDate resolutionDate;
    private String reportedBy;
    @Builder.Default private Instant createdAt = Instant.now();
}
