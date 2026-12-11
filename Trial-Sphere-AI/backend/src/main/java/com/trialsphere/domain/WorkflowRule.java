package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*; import java.time.*;
@Entity @Table(name="workflow_rules") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WorkflowRule {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String name;
 private String triggerType; // MILESTONE_OVERDUE,DOCUMENT_EXPIRING,VISIT_PENDING,QUERY_OPEN,SAFETY_EVENT
 private String actionType; // CREATE_TASK,NOTIFY,ESCALATE
 @Column(length=2000) private String conditionText;
 @Builder.Default private boolean active=true;
 @Builder.Default private Integer runCount=0;
 private Instant lastRunAt; private String lastResult;
 @ManyToOne @JoinColumn(name="organization_id") private ResearchOrganization organization;
 @Builder.Default private Instant createdAt=Instant.now();
}
