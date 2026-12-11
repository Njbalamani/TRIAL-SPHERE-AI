package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="trial_milestones") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TrialMilestone {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="study_id") private ResearchStudy study;
    @Column(nullable=false) private String name;
    private LocalDate plannedDate; private LocalDate completedDate;
    private String status; // PLANNED, IN_PROGRESS, COMPLETED, AT_RISK
    @Column(length=1000) private String notes;
}
