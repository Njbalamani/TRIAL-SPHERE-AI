package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="crf_submissions") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CrfSubmission {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="form_id") private CrfForm form;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @ManyToOne @JoinColumn(name="participant_id") private Participant participant;
 @ManyToOne @JoinColumn(name="visit_id") private StudyVisit visit;
 private String status; // DRAFT,SUBMITTED,QUERIED,REVIEWED,LOCKED
 @Column(length=8000) private String dataJson;
 private String submittedBy;
 @Builder.Default private Instant createdAt=Instant.now();
 private Instant updatedAt;
 private String reviewedBy; private Instant reviewedAt; @Column(length=2000) private String reviewNote;
}
