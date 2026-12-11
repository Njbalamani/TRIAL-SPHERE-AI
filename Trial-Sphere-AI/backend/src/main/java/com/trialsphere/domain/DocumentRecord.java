package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="document_records") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DocumentRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
    @Column(nullable=false) private String name;
    @Column(nullable=false) private String category; // PROTOCOL, CONSENT, REPORT, OTHER
    private String version; private String path; private String contentType; private Long sizeBytes;
    private String uploadedBy; @Builder.Default private Instant uploadedAt = Instant.now();
    @Column(length=2000) private String notes;
}
