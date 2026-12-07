# WPI Pathfinder

Pathfinder is an Android app that puts public WPI information in one place. Students can look up programs, courses, faculty, offices, buildings, housing, dining, and project centers without knowing which website to check first.

The app is written in Java and runs on a SQLite database of 17 tables and 19,890 rows. The database ships with the app, so every search works offline.

## Features

| Screen | What it does |
| --- | --- |
| Programs | Lists programs by department and level, with the courses for each requirement |
| Courses by Subject | Shows course details, prerequisites, cross-listed codes, and the programs that need the course |
| Faculty | Lists faculty by department, with title, office, email, and phone |
| Offices & Resources | Finds the office behind a student resource and the building it is in |
| Campus Buildings | Shows what is inside each building, with a button for directions |
| Housing & Dining | Lists halls by type and dining spots by building, with a form to add, edit, and delete dining spots |
| Project Centers | Filters global project centers by term, region, or director, with bar charts |
| Research Centers | Filters research centers by category or keyword |
| Search | Searches eight tables at once |
| Reports | Shows five ready-made reports as tables |

## Database

The tables are in third normal form, with 18 indexes for the searches and joins the app uses most.

| Area | Tables |
| --- | --- |
| Academics | Department, Program, RequirementGroup, RequirementCourse, Course, CourseCode |
| People | Faculty, FacultyDepartment |
| Campus | Location, Office, Resource, ResidenceHall, DiningLocation |
| Projects and research | ProjectCenter, ProjectCenterTerm, ProjectCenterDirector, ResearchCenter |

The app runs 20 numbered queries, Q1 to Q20. They are all in [SQLCommand.java](app/src/main/java/com/example/pathfinder/constant/SQLCommand.java).

## Getting started

You need a recent version of Android Studio with Android SDK 37, and an emulator or phone running Android 8.0 (API 26) or later.

1. Clone the repository:

   ```bash
   git clone https://github.com/Ajayvarmaramineni/pathfinder.git
   ```

2. Open the `pathfinder` folder in Android Studio and let Gradle sync.
3. Choose a device and press **Run**.

The app copies its database to the device the first time it opens, so there is nothing else to set up.

## Project structure

```
app/src/main/
├── assets/Pathfinder.db        the app's database
├── assets/buildings/           building photos and credits
├── java/com/example/pathfinder/
│   ├── *Activity.java          one class per screen
│   ├── constant/               database name and all SQL
│   ├── util/                   database access and shared list code
│   └── view/                   the table used in Reports
└── res/                        layouts, strings, icons, and colors
WPI_Pathfinder.db               full source data
```

## Built with

- Java and Android Studio
- SQLite
- [MPAndroidChart](https://github.com/PhilJay/MPAndroidChart) 3.1.0 for the bar charts

## Data

The data comes from public wpi.edu pages and the 2026-27 undergraduate and graduate catalogs, collected in fall 2026. Values that WPI does not publish are left blank. Check wpi.edu for the latest information.

## Team

Team 3, MIS 571 Database Applications Design and Development, Worcester Polytechnic Institute, Fall 2026

- Ajay Ramineni
- Niyati Girish Gohil
- Shevlin Jaffe
- Sireesha Bachu

## Credits

The campus photos are from Wikimedia Commons, by Kenneth C. Zirkel (CC BY-SA 4.0), pcarosa (CC BY-SA 4.0), Nicholas LeCompte (CC BY-SA 3.0), and Runningonbrains (public domain). The credit for each building photo is in [credits.txt](app/src/main/assets/buildings/credits.txt).

This is a student project, not an official WPI app. The WPI name, wordmark, and seal are trademarks of Worcester Polytechnic Institute.
