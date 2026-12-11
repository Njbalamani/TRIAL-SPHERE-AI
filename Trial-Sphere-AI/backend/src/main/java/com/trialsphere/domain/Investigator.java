package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="investigators") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Investigator {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String fullName;
    @Column(nullable=false) private String email;
    private String specialty; private String role; private String status; // ACTIVE/INACTIVE
    @ManyToOne @JoinColumn(name="site_id") private ResearchSite site;
    @Builder.Default private Instant createdAt = Instant.now();
}
