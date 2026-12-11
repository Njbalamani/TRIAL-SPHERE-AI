# Data Privacy
- Demo uses synthetic/de-identified participant records (participantCode; minimal demographic fields). No real PHI.
- Access controlled by JWT auth and RBAC roles; audit endpoint restricted.
- Passwords hashed with BCrypt; secrets via environment variables.
- Audit logs capture actor/action/entity/timestamp; not casually editable via UI.
- Document downloads require authenticated API access.
- Logs avoid storing secrets/sensitive participant identifiers.
- For production: configure HTTPS, hardened DB credentials, retention policy, backups, and formal GDPR/21 CFR Part 11 assessment before any compliance claims.
