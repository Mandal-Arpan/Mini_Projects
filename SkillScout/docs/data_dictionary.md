# Data dictionary

All tables use InnoDB and inherit the database's utf8mb4 collation. Entity IDs are unsigned auto-increment integers. Junction tables use composite primary keys. All columns are required except the two salary bounds and closing date.

| Table | Fields and rules |
|---|---|
| companies | company_id (PK), name (unique, 120 chars), industry (80 chars) |
| locations | location_id (PK), city, region, country (80 chars each); unique location triple |
| skills | skill_id (PK), name (unique, 80 chars), category (60 chars) |
| candidates | candidate_id (PK), display_name (100 chars), experience_years (decimal 4,1, nonnegative), location_id (FK) |
| job_postings | job_id (PK), company_id and location_id (FKs), title (120 chars), experience_min (decimal 4,1, nonnegative), salary_min and salary_max (decimal 12,2), posted_on, closes_on, status (OPEN/CLOSED) |
| job_skills | job_id and skill_id (FKs and composite PK), min_level (1–5), importance (REQUIRED/PREFERRED) |
| candidate_skills | candidate_id and skill_id (FKs and composite PK), proficiency (1–5) |
| applications | application_id (PK), candidate_id and job_id (FKs, unique pair), applied_on, status (APPLIED/SHORTLISTED/REJECTED/OFFERED) |
| application_status_audit | audit_id (PK), application_id (FK), old_status, new_status (valid, different application statuses), changed_at (timestamp) |

Salaries are annual INR. Both bounds must be NULL or both present, nonnegative and ordered. A closing date cannot precede the posting date. Foreign keys use the default restrictive delete/update behavior; no cascading deletes. Status fields use VARCHAR with case-sensitive CHECK conditions.

## Relationships and normalization

Companies and locations each have many job postings. Locations have many candidates. Jobs and skills, candidates and skills, and candidates and jobs have many-to-many relationships resolved by job_skills, candidate_skills and applications respectively. Applications have many audit entries.

Entity facts are kept separate from relationship facts. Proficiency belongs to a candidate-skill pair; minimum level belongs to a job-skill pair. Derived scores are not stored. The design targets 3NF.

## Deferred rules

Date-aware job availability, application creation and legal status transitions require routines in A5. The audit table exists now, but automatic logging is not active until the trigger is added. Role filtering will use job titles; no separate role entity is specified. Analytical indexes will be added after baseline EXPLAIN plans are captured.
