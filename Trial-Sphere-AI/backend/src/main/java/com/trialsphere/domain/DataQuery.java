package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="data_queries") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DataQuery {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @ManyToOne @JoinColumn(name="participant_id") private Participant participant;
 @ManyToOne @JoinColumn(name="visit_id") private StudyVisit visit;
 @Column(nullable=false,length=2000) private String question;
 @Column(length=2000) private String response;
 private String status; // OPEN,ANSWERED,CLOSED,CANCELLED
 private String priority; private String assignedTo;
 @Builder.Default private Instant createdAt=Instant.now();
 private Instant resolvedAt;
}
