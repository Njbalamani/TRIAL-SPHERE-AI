package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.math.BigDecimal; import java.time.*;
@Entity @Table(name="study_budgets") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudyBudget {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @ManyToOne @JoinColumn(name="site_id") private ResearchSite site;
 @Column(nullable=false) private String category;
 @Builder.Default private BigDecimal plannedAmount=BigDecimal.ZERO;
 @Builder.Default private BigDecimal actualAmount=BigDecimal.ZERO;
 private String currency; private String status; // PLANNED,APPROVED,INCURRED,PAID
 @Column(length=2000) private String notes;
 @Builder.Default private Instant createdAt=Instant.now();
}
