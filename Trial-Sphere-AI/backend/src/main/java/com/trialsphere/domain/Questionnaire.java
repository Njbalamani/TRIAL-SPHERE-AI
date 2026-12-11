package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="questionnaires") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Questionnaire {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @Column(nullable=false) private String title;
 private String status; // DRAFT,ACTIVE,CLOSED
 @Column(length=4000) private String questionsJson; // [{key,label,type,required}]
 @Builder.Default private Instant createdAt=Instant.now();
}
