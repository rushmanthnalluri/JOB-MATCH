# JobMatch - DSA Recruitment Manager

JobMatch is a Java recruitment-management project that combines a Swing GUI with DSA-backed CLI demonstrations. It manages employers, candidates, jobs, skills, and applications from simple text files in the `data/` folder, or from PostgreSQL when `JOBMATCH_DB_URL` is configured.

## Features

- GUI dashboard with main-menu navigation
- Employer, candidate, job, application, skill, and admin views
- Add employers, candidates, jobs, and applications
- Candidate ranking by job skill match
- Salary-range job search
- Admin analytics for application statuses, salary bands, and skill categories
- Save/reload support for text-backed data files or PostgreSQL
- CLI fallback for the original DSA menus

## Requirements

- Java 17 or newer
- Optional: Maven, if you want to use `pom.xml`

## Run The GUI

From the project root:

```powershell
javac -cp "lib\postgresql-42.7.4.jar" -d target\classes src\db\*.java src\models\*.java src\sorting\*.java src\trees\*.java src\graphs\*.java src\algorithms\*.java src\Main.java src\JobMatchGUI.java
java -cp "target\classes;lib\postgresql-42.7.4.jar" Main
```

The GUI is the default launch mode.

## Run The CLI

```powershell
java -cp "target\classes;lib\postgresql-42.7.4.jar" Main --cli
```

## Swagger Docs

Serve the `docs` folder and open Swagger UI in a browser:

```powershell
python -m http.server 8081 -d docs
```

Then open:

```text
http://localhost:8081/swagger-ui.html
```

The API contract is defined in `docs/openapi.yaml`.

The current app is a Swing/CLI app, so Swagger documents the REST API shape for a future backend. The interactive "Try it out" buttons need a running backend at `http://localhost:8080/api`.

## Online Database

Set `JOBMATCH_DB_URL` to your Neon PostgreSQL connection string before running the app:

```powershell
$env:JOBMATCH_DB_URL = "postgresql://USER:PASSWORD@HOST/neondb?sslmode=require&channel_binding=require"
java -cp "target\classes;lib\postgresql-42.7.4.jar" Main
```

The app creates the PostgreSQL tables automatically. If the online database is empty, it seeds Neon from the current files in `data/` on the first run.

Do not hard-code or commit the real Neon password. Use the environment variable above, or run with:

```powershell
java -Djobmatch.db.url="postgresql://USER:PASSWORD@HOST/neondb?sslmode=require&channel_binding=require" -cp "target\classes;lib\postgresql-42.7.4.jar" Main
```

## Maven Build

If Maven is installed:

```powershell
mvn compile
```

## Data Files

The app reads and writes these files:

- `data/employers.txt`
- `data/candidates.txt`
- `data/jobs.txt`
- `data/applications.txt`
- `data/skills.txt`

Click `Save` in the GUI to persist changes. Closing the GUI also saves the editable data. When `JOBMATCH_DB_URL` is set, saves go to PostgreSQL; otherwise they go to the text files.

## Notes

- Candidate and job IDs are generated automatically.
- Duplicate candidate-job applications are blocked in the GUI.
- The `Skills` file is read-only from the GUI; it is shown as reference data for system tools and admin analytics.
# JOB-MATCH
