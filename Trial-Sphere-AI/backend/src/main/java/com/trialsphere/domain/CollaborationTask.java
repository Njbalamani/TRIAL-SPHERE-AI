package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="collaboration_tasks") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CollaborationTask {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @Column(nullable=false) private String title;
 @Column(length=4000) private String description;
 private String assignedTo; private String priority; private String status; // OPEN,IN_PROGRESS,DONE,BLOCKED
 private LocalDate dueDate;
 @Builder.Default private Instant createdAt=Instant.now();
}
