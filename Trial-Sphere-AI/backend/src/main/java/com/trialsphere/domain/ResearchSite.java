package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="research_sites") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ResearchSite {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    private String country; private String city; private String status; // PENDING, ACTIVE, CLOSED
    private String contactEmail;
    @ManyToOne @JoinColumn(name="organization_id") private ResearchOrganization organization;
    @Builder.Default private Instant createdAt = Instant.now();
}
