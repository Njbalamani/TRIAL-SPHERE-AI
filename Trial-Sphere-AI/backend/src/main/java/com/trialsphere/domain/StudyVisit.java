package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="study_visits") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudyVisit {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="participant_id") private Participant participant;
    @ManyToOne(optional=false) @JoinColumn(name="study_id") private ResearchStudy study;
    @Column(nullable=false) private String visitName;
    private LocalDate scheduledDate; private LocalDate completedDate;
    private String status; // SCHEDULED, COMPLETED, MISSED, CANCELLED
    @Column(length=2000) private String notes;
    @Builder.Default private Instant createdAt = Instant.now();
}
