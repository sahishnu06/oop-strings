-- =====================================================================
-- Career and Skills Recommendation System - database schema (SQLite)
-- Normalised to Third Normal Form (3NF):
--   1NF: every column holds a single value. Lists from the class diagram
--        (qualifications, interests, skills, links...) live in their own
--        tables instead of comma-separated columns.
--   2NF: every junction table has a composite key, and every non-key
--        column depends on the WHOLE key (e.g. proficiency depends on
--        student AND skill, not on either alone).
--   3NF: no non-key column depends on another non-key column. Names and
--        titles are stored once in their own table and referenced by id.
--        Values that can be worked out (e.g. "is this a skill gap?") are
--        calculated in Java, not stored.
-- =====================================================================

-- Foreign keys are switched on per connection in DatabaseManager.getConnection().

-- ---------------------------------------------------------------------
-- Accounts (UserAccount, StudentAccount, CareerAdviserAccount)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id        INTEGER PRIMARY KEY,
    name           TEXT    NOT NULL,
    email          TEXT    NOT NULL UNIQUE COLLATE NOCASE,
    password_hash  TEXT    NOT NULL,
    role           TEXT    NOT NULL CHECK (role IN ('STUDENT', 'ADVISER')),
    created_at     TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- Lookup tables: each name stored exactly once
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS skills (
    skill_id   INTEGER PRIMARY KEY,
    name       TEXT NOT NULL UNIQUE COLLATE NOCASE,
    category   TEXT NOT NULL                       -- "type" in the class diagram
);

CREATE TABLE IF NOT EXISTS qualifications (
    qualification_id INTEGER PRIMARY KEY,
    name             TEXT NOT NULL UNIQUE COLLATE NOCASE
);

CREATE TABLE IF NOT EXISTS interests (
    interest_id INTEGER PRIMARY KEY,
    name        TEXT NOT NULL UNIQUE COLLATE NOCASE
);

-- ---------------------------------------------------------------------
-- Career profiles (CareerProfile) - managed by advisers
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS careers (
    career_id    INTEGER PRIMARY KEY,
    title        TEXT NOT NULL UNIQUE COLLATE NOCASE,
    description  TEXT NOT NULL DEFAULT '',
    sector       TEXT NOT NULL DEFAULT '',
    updated_at   TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- CareerProfile.skillProficiencies : Map<Skill, Integer>
CREATE TABLE IF NOT EXISTS career_skills (
    career_id       INTEGER NOT NULL REFERENCES careers(career_id) ON DELETE CASCADE,
    skill_id        INTEGER NOT NULL REFERENCES skills(skill_id)   ON DELETE CASCADE,
    required_level  INTEGER NOT NULL CHECK (required_level BETWEEN 1 AND 5),
    PRIMARY KEY (career_id, skill_id)
);

-- CareerProfile.requiredQualifications : List<String>
CREATE TABLE IF NOT EXISTS career_qualifications (
    career_id        INTEGER NOT NULL REFERENCES careers(career_id)               ON DELETE CASCADE,
    qualification_id INTEGER NOT NULL REFERENCES qualifications(qualification_id) ON DELETE CASCADE,
    PRIMARY KEY (career_id, qualification_id)
);

-- CareerProfile.relatedInterests : List<String>
CREATE TABLE IF NOT EXISTS career_interests (
    career_id   INTEGER NOT NULL REFERENCES careers(career_id)     ON DELETE CASCADE,
    interest_id INTEGER NOT NULL REFERENCES interests(interest_id) ON DELETE CASCADE,
    PRIMARY KEY (career_id, interest_id)
);

-- ---------------------------------------------------------------------
-- Student profiles (StudentProfile) - one per student account
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS student_profiles (
    student_id     INTEGER PRIMARY KEY REFERENCES users(user_id) ON DELETE CASCADE,
    course         TEXT    NOT NULL DEFAULT '',
    year_of_study  INTEGER CHECK (year_of_study IS NULL OR year_of_study BETWEEN 1 AND 7),
    updated_at     TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- StudentProfile.skillProficiencies : Map<Skill, Integer>  (1 = beginner ... 5 = expert)
CREATE TABLE IF NOT EXISTS student_skills (
    student_id   INTEGER NOT NULL REFERENCES student_profiles(student_id) ON DELETE CASCADE,
    skill_id     INTEGER NOT NULL REFERENCES skills(skill_id)             ON DELETE CASCADE,
    proficiency  INTEGER NOT NULL CHECK (proficiency BETWEEN 1 AND 5),
    PRIMARY KEY (student_id, skill_id)
);

-- StudentProfile.qualifications : List<String>
CREATE TABLE IF NOT EXISTS student_qualifications (
    student_id       INTEGER NOT NULL REFERENCES student_profiles(student_id)     ON DELETE CASCADE,
    qualification_id INTEGER NOT NULL REFERENCES qualifications(qualification_id) ON DELETE CASCADE,
    PRIMARY KEY (student_id, qualification_id)
);

-- StudentProfile.interests : List<String>
CREATE TABLE IF NOT EXISTS student_interests (
    student_id  INTEGER NOT NULL REFERENCES student_profiles(student_id) ON DELETE CASCADE,
    interest_id INTEGER NOT NULL REFERENCES interests(interest_id)       ON DELETE CASCADE,
    PRIMARY KEY (student_id, interest_id)
);

-- StudentProfile.careerPreferences : List<CareerProfile>
CREATE TABLE IF NOT EXISTS student_career_preferences (
    student_id  INTEGER NOT NULL REFERENCES student_profiles(student_id) ON DELETE CASCADE,
    career_id   INTEGER NOT NULL REFERENCES careers(career_id)           ON DELETE CASCADE,
    PRIMARY KEY (student_id, career_id)
);

-- StudentAccount.shortlist : List<CareerProfile>
CREATE TABLE IF NOT EXISTS shortlist (
    student_id  INTEGER NOT NULL REFERENCES users(user_id)     ON DELETE CASCADE,
    career_id   INTEGER NOT NULL REFERENCES careers(career_id) ON DELETE CASCADE,
    added_at    TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (student_id, career_id)
);

-- ---------------------------------------------------------------------
-- Learning resources (LearningResource)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS learning_resources (
    resource_id    INTEGER PRIMARY KEY,
    title          TEXT NOT NULL,
    description    TEXT NOT NULL DEFAULT '',
    resource_type  TEXT NOT NULL DEFAULT 'Course'   -- Course, Book, Video, Workshop...
);

-- LearningResource.links : List<String>
CREATE TABLE IF NOT EXISTS resource_links (
    link_id      INTEGER PRIMARY KEY,
    resource_id  INTEGER NOT NULL REFERENCES learning_resources(resource_id) ON DELETE CASCADE,
    url          TEXT    NOT NULL,
    UNIQUE (resource_id, url)
);

-- Skill.learningResources : which resources help close a gap in which skill (many-to-many)
CREATE TABLE IF NOT EXISTS resource_skills (
    resource_id  INTEGER NOT NULL REFERENCES learning_resources(resource_id) ON DELETE CASCADE,
    skill_id     INTEGER NOT NULL REFERENCES skills(skill_id)                ON DELETE CASCADE,
    PRIMARY KEY (resource_id, skill_id)
);

-- ---------------------------------------------------------------------
-- Recommendation history (state machine: CURRENT -> OUTDATED -> ARCHIVED)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS recommendation_runs (
    run_id      INTEGER PRIMARY KEY,
    student_id  INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    strategy    TEXT    NOT NULL,
    status      TEXT    NOT NULL DEFAULT 'CURRENT'
                        CHECK (status IN ('CURRENT', 'OUTDATED', 'ARCHIVED')),
    created_at  TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- One row per career scored in a run
CREATE TABLE IF NOT EXISTS recommendation_results (
    result_id   INTEGER PRIMARY KEY,
    run_id      INTEGER NOT NULL REFERENCES recommendation_runs(run_id) ON DELETE CASCADE,
    career_id   INTEGER NOT NULL REFERENCES careers(career_id)          ON DELETE CASCADE,
    score       REAL    NOT NULL CHECK (score BETWEEN 0 AND 100),
    rank        INTEGER NOT NULL CHECK (rank >= 1),
    UNIQUE (run_id, career_id),
    UNIQUE (run_id, rank)
);

-- Snapshot of each skill comparison at the time of the run, so history
-- still makes sense after the student improves or the career changes.
-- "Matched" vs "gap" is NOT stored: it is derived (student_level >= required_level).
CREATE TABLE IF NOT EXISTS result_skill_details (
    result_id       INTEGER NOT NULL REFERENCES recommendation_results(result_id) ON DELETE CASCADE,
    skill_id        INTEGER NOT NULL REFERENCES skills(skill_id)                  ON DELETE CASCADE,
    student_level   INTEGER NOT NULL CHECK (student_level BETWEEN 0 AND 5),   -- 0 = skill not held
    required_level  INTEGER NOT NULL CHECK (required_level BETWEEN 1 AND 5),
    PRIMARY KEY (result_id, skill_id)
);

-- Indexes for the lookups the app does most often
CREATE INDEX IF NOT EXISTS idx_runs_student      ON recommendation_runs(student_id, status);
CREATE INDEX IF NOT EXISTS idx_results_run       ON recommendation_results(run_id);
CREATE INDEX IF NOT EXISTS idx_resource_skills   ON resource_skills(skill_id);
CREATE INDEX IF NOT EXISTS idx_career_skills     ON career_skills(skill_id);
