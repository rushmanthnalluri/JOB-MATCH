# JobMatch - DSA Recruitment Manager

JobMatch is a Java recruitment-management project that combines a Swing GUI with DSA-backed CLI demonstrations. It manages employers, candidates, jobs, skills, and applications from simple text files in the `data/` folder.

## Features

- GUI dashboard with main-menu navigation
- Employer, candidate, job, application, skill, and admin views
- Add employers, candidates, jobs, and applications
- Candidate ranking by job skill match
- Salary-range job search
- Admin analytics for application statuses, salary bands, and skill categories
- Save/reload support for text-backed data files
- CLI fallback for the original DSA menus

## Requirements

- Java 17 or newer
- Optional: Maven, if you want to use `pom.xml`

## Run The GUI

From the project root:

```powershell
javac -d target\classes src\models\*.java src\sorting\*.java src\trees\*.java src\graphs\*.java src\algorithms\*.java src\Main.java src\JobMatchGUI.java
java -cp target\classes Main
```

The GUI is the default launch mode.

## Run The CLI

```powershell
java -cp target\classes Main --cli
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

Click `Save` in the GUI to persist changes. Closing the GUI also saves the editable data.

## Notes

- Candidate and job IDs are generated automatically.
- Duplicate candidate-job applications are blocked in the GUI.
- The `Skills` file is read-only from the GUI; it is shown as reference data for system tools and admin analytics.
# JOB-MATCH
