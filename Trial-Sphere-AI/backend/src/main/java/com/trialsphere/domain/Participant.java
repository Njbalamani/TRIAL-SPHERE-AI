package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="participants") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Participant {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true) private String participantCode; // de-identified
    private Integer age; private String sex; // synthetic/de-identified
    private String status; // SCREENING, ENROLLED, ACTIVE, COMPLETED, WITHDRAWN
    private LocalDate enrollmentDate;
    @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
    @ManyToOne @JoinColumn(name="site_id") private ResearchSite site;
    @Builder.Default private Instant createdAt = Instant.now();
}
