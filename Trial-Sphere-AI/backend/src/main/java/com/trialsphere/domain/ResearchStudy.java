package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="research_studies") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ResearchStudy {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true) private String code;
    @Column(nullable=false) private String title;
    @Column(length=4000) private String objective;
    private String phase; // I/II/III/IV
    private String therapeuticArea;
    private String status; // PLANNED, RECRUITING, ACTIVE, COMPLETED, ON_HOLD
    private LocalDate startDate; private LocalDate endDate;
    private Integer targetEnrollment;
    @ManyToOne @JoinColumn(name="organization_id") private ResearchOrganization organization;
    @Builder.Default private Instant createdAt = Instant.now();
}
