package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*; import java.util.*;
@Entity @Table(name="research_organizations") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ResearchOrganization {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true) private String name;
    private String type; private String country; private String contactEmail; private String status;
    @Builder.Default private Instant createdAt = Instant.now();
}
