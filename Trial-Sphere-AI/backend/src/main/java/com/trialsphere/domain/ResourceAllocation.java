package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="resource_allocations") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ResourceAllocation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="study_id") private ResearchStudy study;
 @ManyToOne @JoinColumn(name="site_id") private ResearchSite site;
 @Column(nullable=false) private String resourceName;
 private String role; private String status; // PLANNED,ACTIVE,COMPLETED
 @Builder.Default private Double allocationPercent=0.0;
 private LocalDate startDate; private LocalDate endDate;
 @Column(length=1000) private String notes;
 @Builder.Default private Instant createdAt=Instant.now();
}
