package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*; import java.util.*;
@Entity @Table(name="crf_forms") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CrfForm {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @Column(nullable=false) private String name;
 private String versionLabel; private String status; // DRAFT,PUBLISHED,RETIRED
 @Column(length=2000) private String description;
 @Builder.Default private Instant createdAt=Instant.now();
 private Instant publishedAt;
}
