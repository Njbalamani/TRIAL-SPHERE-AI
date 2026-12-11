package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="research_observations") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ResearchObservation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="visit_id") private StudyVisit visit;
    @Column(nullable=false) private String observationType;
    @Column(length=2000) private String valueText;
    private String unit; private String recordedBy; private LocalDate recordDate;
    @Builder.Default private boolean flagged = false; private String flagReason;
    @Builder.Default private Instant createdAt = Instant.now();
}
