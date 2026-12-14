USE skillscout;

CREATE TABLE companies (
    company_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    industry VARCHAR(80) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE locations (
    location_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    city VARCHAR(80) NOT NULL,
    region VARCHAR(80) NOT NULL,
    country VARCHAR(80) NOT NULL,
    UNIQUE (city, region, country)
) ENGINE=InnoDB;

CREATE TABLE skills (
    skill_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    category VARCHAR(60) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE candidates (
    candidate_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    display_name VARCHAR(100) NOT NULL,
    experience_years DECIMAL(4,1) NOT NULL,
    location_id INT UNSIGNED NOT NULL,
    CONSTRAINT chk_candidate_experience CHECK (experience_years >= 0),
    CONSTRAINT fk_candidate_location FOREIGN KEY (location_id) REFERENCES locations(location_id)
) ENGINE=InnoDB;

CREATE TABLE job_postings (
    job_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    company_id INT UNSIGNED NOT NULL,
    location_id INT UNSIGNED NOT NULL,
    title VARCHAR(120) NOT NULL,
    experience_min DECIMAL(4,1) NOT NULL,
    salary_min DECIMAL(12,2),
    salary_max DECIMAL(12,2),
    posted_on DATE NOT NULL,
    closes_on DATE,
    status VARCHAR(6) NOT NULL DEFAULT 'OPEN',
    CONSTRAINT chk_job_experience CHECK (experience_min >= 0),
    CONSTRAINT chk_job_salary CHECK (
        (salary_min IS NULL AND salary_max IS NULL) OR
        (salary_min IS NOT NULL AND salary_max IS NOT NULL
         AND salary_min >= 0 AND salary_max >= salary_min)
    ),
    CONSTRAINT chk_job_dates CHECK (closes_on IS NULL OR closes_on >= posted_on),
    CONSTRAINT chk_job_status CHECK (BINARY status IN ('OPEN', 'CLOSED')),
    CONSTRAINT fk_job_company FOREIGN KEY (company_id) REFERENCES companies(company_id),
    CONSTRAINT fk_job_location FOREIGN KEY (location_id) REFERENCES locations(location_id)
) ENGINE=InnoDB;

CREATE TABLE job_skills (
    job_id INT UNSIGNED NOT NULL,
    skill_id INT UNSIGNED NOT NULL,
    min_level TINYINT UNSIGNED NOT NULL,
    importance VARCHAR(9) NOT NULL,
    PRIMARY KEY (job_id, skill_id),
    CONSTRAINT chk_job_skill_level CHECK (min_level BETWEEN 1 AND 5),
    CONSTRAINT chk_skill_importance CHECK (BINARY importance IN ('REQUIRED', 'PREFERRED')),
    CONSTRAINT fk_job_skill_job FOREIGN KEY (job_id) REFERENCES job_postings(job_id),
    CONSTRAINT fk_job_skill_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id)
) ENGINE=InnoDB;

CREATE TABLE candidate_skills (
    candidate_id INT UNSIGNED NOT NULL,
    skill_id INT UNSIGNED NOT NULL,
    proficiency TINYINT UNSIGNED NOT NULL,
    PRIMARY KEY (candidate_id, skill_id),
    CONSTRAINT chk_candidate_skill_level CHECK (proficiency BETWEEN 1 AND 5),
    CONSTRAINT fk_candidate_skill_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id),
    CONSTRAINT fk_candidate_skill_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id)
) ENGINE=InnoDB;

CREATE TABLE applications (
    application_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    candidate_id INT UNSIGNED NOT NULL,
    job_id INT UNSIGNED NOT NULL,
    applied_on DATE NOT NULL,
    status VARCHAR(11) NOT NULL DEFAULT 'APPLIED',
    UNIQUE (candidate_id, job_id),
    CONSTRAINT chk_application_status CHECK (BINARY status IN ('APPLIED', 'SHORTLISTED', 'REJECTED', 'OFFERED')),
    CONSTRAINT fk_application_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id),
    CONSTRAINT fk_application_job FOREIGN KEY (job_id) REFERENCES job_postings(job_id)
) ENGINE=InnoDB;

CREATE TABLE application_status_audit (
    audit_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    application_id INT UNSIGNED NOT NULL,
    old_status VARCHAR(11) NOT NULL,
    new_status VARCHAR(11) NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_audit_old_status CHECK (BINARY old_status IN ('APPLIED', 'SHORTLISTED', 'REJECTED', 'OFFERED')),
    CONSTRAINT chk_audit_new_status CHECK (BINARY new_status IN ('APPLIED', 'SHORTLISTED', 'REJECTED', 'OFFERED')),
    CONSTRAINT chk_audit_change CHECK (old_status <> new_status),
    CONSTRAINT fk_audit_application FOREIGN KEY (application_id) REFERENCES applications(application_id)
) ENGINE=InnoDB;
