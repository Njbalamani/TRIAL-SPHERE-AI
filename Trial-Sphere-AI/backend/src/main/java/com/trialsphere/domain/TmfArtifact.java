package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="tmf_artifacts") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TmfArtifact {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @ManyToOne @JoinColumn(name="site_id") private ResearchSite site;
 @Column(nullable=false) private String artifactName;
 private String tmfSection; private String artifactType; private String status; // MISSING,DRAFT,REVIEW,APPROVED,EXPIRED
 private String versionLabel; private LocalDate expiryDate; private String ownerName;
 @Column(length=2000) private String notes;
 @Builder.Default private Instant createdAt=Instant.now();
}
