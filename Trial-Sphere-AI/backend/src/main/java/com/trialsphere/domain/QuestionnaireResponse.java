package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="questionnaire_responses") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QuestionnaireResponse {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="questionnaire_id") private Questionnaire questionnaire;
 @ManyToOne @JoinColumn(name="participant_id") private Participant participant;
 @Column(length=8000) private String answersJson;
 private String status; // SUBMITTED,REVIEWED
 @Builder.Default private Instant submittedAt=Instant.now();
}
