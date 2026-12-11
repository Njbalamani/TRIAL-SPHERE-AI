package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="eligibility_assessments") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EligibilityAssessment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="participant_id") private Participant participant;
    private Boolean eligible;
    @Column(length=2000) private String criteriaSummary;
    private String assessedBy; private LocalDate assessmentDate;
    @Builder.Default private Instant createdAt = Instant.now();
}
