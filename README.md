# Virtual Scroll Access System (VSAS)

A terminal-based Java application for storing, browsing and sharing digital scrolls (binary files). Built by Tutorial 12, Group 05 for SOFT2412/COMP9412 using Scrum and CI/CD (GitHub, Gradle, JUnit, JaCoCo, Jenkins).

## Requirements

- Java 21 or later (`java -version` to check)
- No other installs needed. The Gradle wrapper downloads Gradle automatically

## Run the application

**Option 1: runnable JAR (recommended for offline testing)**
```bash
./gradlew fatJar
java -jar app/build/libs/app-all.jar
```

**Option 2: from source**
```bash
./gradlew installDist
app/build/install/app/bin/app
```

On Windows use `gradlew.bat` instead of `./gradlew`, and `app\build\install\app\bin\app.bat`.

Data is saved in a `data/` folder in the directory you run the app from. Delete it to start fresh.

## Default admin account

- Username: `admin`
- Password: `admin123`

## Features

- **Users:** register with full name, email, phone, username, password and unique ID key; log in; continue as guest (view and preview only)
- **Security:** passwords hashed before storage and hidden while typing; must be 8 to 14 characters with an uppercase letter, lowercase letter, number and special character
- **Scrolls:** upload binary files, edit or delete your own scrolls, download from the scroll view screen
- **Scroll seeker:** filter by uploader ID, scroll ID, name or upload date; preview any scroll (text shows the start of the file, binary shows the first bytes in hex)
- **Admin:** view all users, add and delete users, create admin or general users, view upload/download statistics

Scroll IDs are generated automatically in the format `S` + 6 digits (e.g. `S482913`).

## Run the tests

```bash
./gradlew test
```

Test report: `app/build/reports/tests/test/index.html`

## Code coverage

```bash
./gradlew test jacocoTestReport jacocoTestCoverageVerification
```

Coverage report: `app/build/reports/jacoco/test/html/index.html`. The build fails if instruction coverage drops below 75%.

## Continuous integration

A `Jenkinsfile` in the project root defines the pipeline: Jenkins polls the repository every 2 minutes, builds the project, runs all unit tests and checks coverage with JaCoCo.

## Project structure

```
app/src/main/java/vsas/
  model/     User, UserType, Scroll
  service/   business logic (login, registration, uploads, filters, preview, admin)
  storage/   JSON persistence for users and scrolls
  ui/        terminal menus and screens
app/src/test/java/vsas/   unit tests
```

## Team

Vaamaa Kulkarni, Sumaiya Noorul Jamal, Solongo Uuganbayar, Sumethear Meng