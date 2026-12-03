# Database and data access layer

SQLite database, created automatically as `career_app.db` in the folder the app runs from.
Tables are built from `src/main/resources/db/schema.sql`; starter careers, skills and
resources come from `seed.sql` (only loaded when the database is empty).

To reset to a clean database, close the app and delete `career_app.db`.

## Entity-relationship diagram

```mermaid
erDiagram
    users ||--o| student_profiles : "has"
    users ||--o{ shortlist : "saves"
    users ||--o{ recommendation_runs : "receives"

    student_profiles ||--o{ student_skills : "rates"
    student_profiles ||--o{ student_qualifications : "holds"
    student_profiles ||--o{ student_interests : "has"
    student_profiles ||--o{ student_career_preferences : "prefers"

    careers ||--o{ career_skills : "requires"
    careers ||--o{ career_qualifications : "requires"
    careers ||--o{ career_interests : "relates to"
    careers ||--o{ shortlist : "appears in"
    careers ||--o{ student_career_preferences : "preferred in"
    careers ||--o{ recommendation_results : "scored in"

    skills ||--o{ student_skills : ""
    skills ||--o{ career_skills : ""
    skills ||--o{ resource_skills : ""
    skills ||--o{ result_skill_details : ""
    qualifications ||--o{ student_qualifications : ""
    qualifications ||--o{ career_qualifications : ""
    interests ||--o{ student_interests : ""
    interests ||--o{ career_interests : ""

    learning_resources ||--o{ resource_links : "has"
    learning_resources ||--o{ resource_skills : "develops"

    recommendation_runs ||--o{ recommendation_results : "contains"
    recommendation_results ||--o{ result_skill_details : "compares"

    users {
        int user_id PK
        text name
        text email UK
        text password_hash
        text role
    }
    student_profiles {
        int student_id PK,FK
        text course
        int year_of_study
    }
    skills {
        int skill_id PK
        text name UK
        text category
    }
    careers {
        int career_id PK
        text title UK
        text description
        text sector
    }
    career_skills {
        int career_id PK,FK
        int skill_id PK,FK
        int required_level
    }
    student_skills {
        int student_id PK,FK
        int skill_id PK,FK
        int proficiency
    }
    learning_resources {
        int resource_id PK
        text title
        text description
        text resource_type
    }
    recommendation_runs {
        int run_id PK
        int student_id FK
        text strategy
        text status
    }
    recommendation_results {
        int result_id PK
        int run_id FK
        int career_id FK
        real score
        int rank
    }
    result_skill_details {
        int result_id PK,FK
        int skill_id PK,FK
        int student_level
        int required_level
    }
```

## Tables

| Table | Holds | Key |
|---|---|---|
| `users` | Every account; `role` is STUDENT or ADVISER | `user_id` |
| `student_profiles` | Course and year for a student (1-to-1 with users) | `student_id` |
| `skills`, `qualifications`, `interests` | Lookup lists: each name stored once | own id |
| `careers` | Career profiles | `career_id` |
| `career_skills` | Skill + required level (1-5) per career | (`career_id`, `skill_id`) |
| `career_qualifications`, `career_interests` | Career's qualifications / interests | composite |
| `student_skills` | Student's rating (1-5) per skill | (`student_id`, `skill_id`) |
| `student_qualifications`, `student_interests`, `student_career_preferences` | Student's lists | composite |
| `shortlist` | Careers a student saved | (`student_id`, `career_id`) |
| `learning_resources`, `resource_links` | Resources and their URLs | `resource_id` / `link_id` |
| `resource_skills` | Which skills each resource develops | (`resource_id`, `skill_id`) |
| `recommendation_runs` | One row per "Generate" click; status CURRENT / OUTDATED / ARCHIVED | `run_id` |
| `recommendation_results` | Score and rank of each career in a run | `result_id` |
| `result_skill_details` | Student vs required level per skill, at the time of the run | (`result_id`, `skill_id`) |

## Design decisions worth knowing (useful for the normalisation write-up)

- **Lists in the class diagram became tables.** `qualifications`, `interests`, skill maps and
  resource `links` would break 1NF as comma-separated columns.
- **Composite keys on junction tables** (e.g. `student_skills`): `proficiency` depends on the
  student *and* the skill together, which is what 2NF requires.
- **Names stored once.** A qualification name lives only in `qualifications`; students and careers
  point to it by id. Renaming it in one place fixes it everywhere (no update anomalies) - 3NF.
- **"Matched" or "gap" is not stored.** It is derived from `student_level < required_level`, so
  storing it would be a transitive dependency. `SkillComparison.isGap()` calculates it.
- **History stores levels as they were.** `result_skill_details` keeps the student's and the
  career's levels at the time of the run, because both change later. These are facts about the run,
  not copies of current data.
- **Career titles are not copied into results**, so deleting a career removes it from history too
  (ON DELETE CASCADE). Any run that scored it is marked OUTDATED first.

## Using the DAOs

```java
DataStore data = DataStore.open();                       // once, at start-up

// accounts (password hashing is done by the auth code, not here)
data.users().create(new StudentAccount(name, email, hash));
Optional<UserAccount> u = data.users().findByEmail(email);
if (u.isPresent() && u.get() instanceof StudentAccount s) { /* open student dashboard */ }

// student profile
StudentProfile p = data.profiles().getProfile(id).orElse(new StudentProfile(id));
p.rateSkill(data.skills().findByName("Java").orElseThrow(), 3);
data.profiles().saveProfile(p);                          // marks current run OUTDATED

// careers and resources (adviser)
List<CareerProfile> careers = data.careers().getCareers();
data.careers().update(career);                           // marks runs using it OUTDATED
Map<Skill, List<LearningResource>> help = data.resources().findFor(gapSkills);

// recommendations
int runId = data.recommendations().saveRun(run);         // archives previous runs
Optional<RecommendationRun> latest = data.recommendations().getLatestRun(id);
List<RecommendationRun> history = data.recommendations().getHistory(id);
List<RecommendationRun> forAdviser = data.recommendations().getLatestRunsForAllStudents();

// shortlist
data.shortlist().saveToShortlist(studentId, careerId);
```

**Errors:** every DAO throws `DataAccessException` (unchecked) when the database fails, and
`DuplicateEntryException` (a subclass) for a taken email or career title. Bad input such as a
skill level outside 1-5 throws `IllegalArgumentException`. Catch these in the controller and
show the message in an alert.
