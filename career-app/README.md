# Career Recommender: Part 2 (model, authentication and validation)

Java 17, Maven. Run the tests with `mvn test` (36 unit tests).

## Packages
- `com.careerapp.model`: domain classes. `Entity` -> `User` (abstract) -> `Student` / `CareerAdviser`;
  `Entity` -> `NamedEntity` -> `Skill` / `Sector` / `Interest`; plus `Career`, `SkillRequirement`,
  `SkillRating`, `Qualification`, `LearningResource`, `SkillComparison`, `RecommendationResult`,
  `RecommendationRun`, `ShortlistEntry` and the enums `Role`, `Permission`, `ProficiencyLevel` (0-5), `ResourceType`.
- `com.careerapp.auth`: `AuthService` (register, login, logout, updateDetails, changePassword, deleteAccount),
  `PasswordHasher` (PBKDF2 with a random salt), `Session` (signed-in user + `require(Permission)`),
  `UserRepository` (storage interface) and `InMemoryUserRepository` (used by tests).
- `com.careerapp.util.Validator`: every input rule; throws `ValidationException` with a message ready to show in the GUI.
- `com.careerapp.exception`: `CareerAppException` (abstract) -> `ValidationException`, `AuthenticationException`,
  `AuthorizationException`; `DataAccessException` (unchecked) for wrapping `SQLException`.

## How the other parts plug in
**Part 1, database and DAOs**
- Write `UserDao implements UserRepository`. Store `password_hash` as one TEXT column (the hasher's
  `iterations:salt:hash` string). In `findByEmail`, compare case-insensitively.
- When reading a user row, build the right subclass with `AuthService.createUser(role, name, email)`,
  then call `setId`, `setPasswordHash` and `setCreatedAt`.
- Store `Role` with `role.name()` and read it with `Role.valueOf(...)`. Store proficiency levels with
  `getValue()` and read them with `ProficiencyLevel.fromValue(int)`.
- Wrap `SQLException` in `DataAccessException`.

**Part 3, recommendation engine and services**
- Compare skills with `student.getProficiency(skill)` against `SkillRequirement.getRequiredLevel()` and
  `getWeight()`, and build a `SkillComparison` for each requirement.
- Return `RecommendationResult(career, score, comparisons)`. It already gives `getMatchedSkills()`,
  `getSkillGaps()` and `getMatchBand()`. Group the results in a `RecommendationRun` to save the history.
- Use `student.hasSkills()` for the "no skills" alt fragment in the sequence diagram.
- Start each protected service method with `Session.require(Permission.X)`.
- Call `Validator.validateCareer`, `validateResource` and `validateStudentProfile` before saving.

**Part 4, GUI**
- Log-in screen: `authService.login(email, pw)`. Catch `AuthenticationException` and show `getMessage()`.
- Pick the dashboard from `user.getRole()`. Use `user.getWelcomeMessage()` for the header text.
- Catch `CareerAppException` around every action and show `getMessage()` in a dialog.
- For text fields that should hold numbers, use `Validator.parseInt(text, "Field name", min, max)`.

`docs/class-diagram-part2.puml` holds the PlantUML source for this part of the class diagram, so it can be
merged into the group's full class diagram.
