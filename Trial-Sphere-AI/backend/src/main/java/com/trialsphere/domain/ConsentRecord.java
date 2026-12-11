package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="consent_records") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ConsentRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="participant_id") private Participant participant;
    @Column(nullable=false) private String consentType;
    @Column(nullable=false) private String status; // OBTAINED, PENDING, WITHDRAWN
    private LocalDate consentDate; private String version; private String notes;
    @Builder.Default private Instant createdAt = Instant.now();
}
