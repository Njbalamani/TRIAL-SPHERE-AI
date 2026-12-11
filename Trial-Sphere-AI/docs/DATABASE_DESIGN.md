# Database Design
Primary entities:
- User, Role (M2M user_roles)
- ResearchOrganization (1-M ResearchStudy, 1-M ResearchSite)
- ResearchStudy (1-M StudyProtocol, TrialMilestone, Participant, StudyVisit, AdverseEvent, ProtocolDeviation, DocumentRecord)
- ResearchSite (1-M Investigator, Participant)
- Participant (1-M ConsentRecord, EligibilityAssessment, StudyVisit, AdverseEvent) - de-identified (participantCode, age/sex demo only)
- StudyVisit (1-M ResearchObservation)
- DocumentRecord (metadata + stored file path)
- AuditEvent (actor, action, entityType, entityId, details, timestamp)

Constraints: unique emails/codes, FKs via JPA, enum/string statuses, timestamps. Dev uses H2 file (PostgreSQL mode) with `ddl-auto=update`; Docker targets PostgreSQL. See `database/schema.sql` for reference schema.
