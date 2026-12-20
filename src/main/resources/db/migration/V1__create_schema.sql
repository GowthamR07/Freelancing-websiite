CREATE TABLE accounts (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    phone         VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    created_at    DATETIME(6)  NOT NULL,
    CONSTRAINT uk_accounts_email UNIQUE (email),
    CONSTRAINT ck_accounts_role CHECK (role IN ('CLIENT', 'FREELANCER'))
);

CREATE TABLE freelancer_profiles (
    id                  BIGINT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    account_id          BIGINT         NOT NULL,
    bio                 VARCHAR(1000),
    years_of_experience INT            NOT NULL,
    hourly_rate         DECIMAL(10, 2),
    CONSTRAINT uk_profiles_account UNIQUE (account_id),
    CONSTRAINT fk_profiles_account FOREIGN KEY (account_id) REFERENCES accounts (id),
    CONSTRAINT ck_profiles_experience CHECK (years_of_experience >= 0)
);

-- Supports the "minimum experience" filter and the default sort order.
CREATE INDEX ix_profiles_experience ON freelancer_profiles (years_of_experience);

CREATE TABLE skills (
    id   BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    CONSTRAINT uk_skills_name UNIQUE (name)
);

CREATE TABLE freelancer_skills (
    id                BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    profile_id        BIGINT      NOT NULL,
    skill_id          BIGINT      NOT NULL,
    proficiency_level VARCHAR(20) NOT NULL,
    CONSTRAINT uk_freelancer_skill UNIQUE (profile_id, skill_id),
    CONSTRAINT fk_freelancer_skills_profile FOREIGN KEY (profile_id) REFERENCES freelancer_profiles (id),
    CONSTRAINT fk_freelancer_skills_skill FOREIGN KEY (skill_id) REFERENCES skills (id)
);

CREATE TABLE projects (
    id            BIGINT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(255)   NOT NULL,
    description   VARCHAR(2000)  NOT NULL,
    client_id     BIGINT         NOT NULL,
    freelancer_id BIGINT         NOT NULL,
    status        VARCHAR(20)    NOT NULL,
    budget        DECIMAL(10, 2) NOT NULL,
    created_at    DATETIME(6)    NOT NULL,
    started_at    DATETIME(6),
    completed_at  DATETIME(6),
    version       BIGINT         NOT NULL,
    CONSTRAINT fk_projects_client FOREIGN KEY (client_id) REFERENCES accounts (id),
    CONSTRAINT fk_projects_freelancer FOREIGN KEY (freelancer_id) REFERENCES freelancer_profiles (id),
    CONSTRAINT ck_projects_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT ck_projects_budget CHECK (budget > 0)
);
