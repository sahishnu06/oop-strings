# AI-Assisted Career and Skills Recommendation System

MOD004881 group project (Element 010).

## Running it

Requirements: JDK 25 or newer. Open the folder in IntelliJ IDEA (or NetBeans / Eclipse) as a
**Maven project**; the IDE downloads the dependencies from `pom.xml`.

Run the tests: right-click `src/test/java` > Run All Tests, or `mvn test` from a terminal.
The database file `career_app.db` is created automatically the first time the app runs.

## Project structure

```
src/main/java/careerapp/
    db/      DatabaseManager, exceptions            (1. Database and DAOs)
    dao/     one DAO per area + DataStore           (1. Database and DAOs)
    model/   UserAccount, StudentProfile, ...       (2. Model, authentication and validation)
    auth/    login, password hashing, validation    (2.)
    service/ RecommendationService, strategies      (3. Recommendation engine and services)
    gui/      JavaFX / Swing screens and Main       (4. GUI Controllers)
src/main/resources/
    db/
        schema.sql    all tables
        seed.sql      starter careers, skills, resources
    views/            GUI views
    style.css         GUI style
src/test/java/careerapp/   unit tests
docs/DATABASE.md           tables, ER diagram, how to use the DAOs
```

## Team

| Part | Owner |
|---|---|
| 1. Database and DAOs | |
| 2. Model, authentication and validation | |
| 3. Recommendation engine and services | |
| 4. GUI, screenshots and report | Brian Mawson|

## Git workflow

Never push straight to `main`. Each person works on their own branch and opens a pull request:

```
git checkout main
git pull
git checkout -b feature/<your-part>
# ...work, then:
git add .
git commit -m "Short description of what changed"
git push -u origin feature/<your-part>
```
Then open a Pull Request on GitHub and ask one teammate to look at it before merging.
