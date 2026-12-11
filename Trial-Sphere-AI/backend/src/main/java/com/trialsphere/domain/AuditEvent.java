package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="audit_events") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditEvent {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Builder.Default private Instant timestamp = Instant.now();
    private String actorEmail; private String action; private String entityType; private String entityId;
    @Column(length=2000) private String details;
}
