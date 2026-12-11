package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*; import java.math.BigDecimal;
@Entity @Table(name="contract_records") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ContractRecord {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @ManyToOne @JoinColumn(name="site_id") private ResearchSite site;
 @Column(nullable=false) private String contractType;
 @Column(nullable=false) private String partyName;
 private String status; // DRAFT,IN_REVIEW,APPROVED,ACTIVE,EXPIRED
 private LocalDate effectiveDate; private LocalDate expiryDate;
 private BigDecimal valueAmount; private String currency;
 @Column(length=2000) private String notes;
 @Builder.Default private Instant createdAt=Instant.now();
}
