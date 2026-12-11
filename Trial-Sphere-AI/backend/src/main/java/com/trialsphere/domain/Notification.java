package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="notifications") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String title;
 @Column(length=2000) private String message;
 private String severity; // INFO,WARN,CRITICAL
 private String audienceRole; private String relatedEntity; private String relatedId;
 @Builder.Default private boolean readFlag=false;
 @ManyToOne @JoinColumn(name="organization_id") private ResearchOrganization organization;
 @Builder.Default private Instant createdAt=Instant.now();
}
