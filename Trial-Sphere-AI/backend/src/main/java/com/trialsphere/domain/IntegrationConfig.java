package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="integration_configs") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class IntegrationConfig {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String providerName;
 private String integrationType; // EDC,CTMS,eTMF,LAB,NOTIFICATION,WEBHOOK
 private String baseUrl; private String status; // CONFIGURED,CONNECTED,ERROR,DISABLED
 @Column(length=1000) private String configNote; // non-secret metadata only
 private String lastCheckMessage; private Instant lastCheckedAt;
 @ManyToOne @JoinColumn(name="organization_id") private ResearchOrganization organization;
 @Builder.Default private Instant createdAt=Instant.now();
}
