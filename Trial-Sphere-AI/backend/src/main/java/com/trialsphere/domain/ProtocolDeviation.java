package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="protocol_deviations") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProtocolDeviation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="study_id") private ResearchStudy study;
    @ManyToOne @JoinColumn(name="site_id") private ResearchSite site;
    @Column(nullable=false) private String category;
    @Column(length=2000) private String description;
    private String severity; // MINOR/MAJOR
    private String status; // OPEN, REVIEWED, CLOSED
    private LocalDate occurredDate; private String reportedBy;
    @Builder.Default private Instant createdAt = Instant.now();
}
