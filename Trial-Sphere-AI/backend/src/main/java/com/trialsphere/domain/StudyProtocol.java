package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="study_protocols") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudyProtocol {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="study_id") private ResearchStudy study;
    @Column(nullable=false) private String version;
    @Column(nullable=false) private String title;
    @Column(length=4000) private String summary;
    private String status; // DRAFT, ACTIVE, SUPERSEDED
    private LocalDate effectiveDate;
    @Builder.Default private Instant createdAt = Instant.now();
}
