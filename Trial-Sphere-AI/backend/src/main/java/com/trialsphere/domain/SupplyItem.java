package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="supply_items") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SupplyItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @ManyToOne @JoinColumn(name="site_id") private ResearchSite site;
 @Column(nullable=false) private String itemName;
 private String lotNumber; private String status; // AVAILABLE,ALLOCATED,SHIPPED,RECEIVED,QUARANTINED,EXPIRED
 @Builder.Default private Integer quantity=0;
 private LocalDate expiryDate; private String storageCondition;
 @Column(length=2000) private String notes;
 @Builder.Default private Instant createdAt=Instant.now();
}
