# LMS P3 Quiz / Examination Engine

Java console + JDBC + MySQL + generated HTML leaderboard.

## Required Setup

1. Install JDK 21 or newer.
2. Install Apache Maven.
3. Install MySQL Server.
4. Create and seed the database:

```sql
SOURCE database/schema.sql;
SOURCE database/seed.sql;
```

If you run the SQL from MySQL Workbench, open `database/schema.sql` first, run it, then run `database/seed.sql`.

## Database Connection

By default the app uses:

- URL: `jdbc:mysql://localhost:3306/quiz_db`
- User: `root`
- Password: empty

You can override these with environment variables:

```powershell
$env:QUIZ_DB_URL="jdbc:mysql://localhost:3306/quiz_db"
$env:QUIZ_DB_USER="root"
$env:QUIZ_DB_PASSWORD="your_mysql_password"
```

## Run

```powershell
mvn clean compile
mvn exec:java
```

## Assignment Rules Covered

- MySQL tables for students, questions, options, submissions, and submitted answers.
- Seeded question bank with 20 questions across categories.
- JDBC loads questions, saves submissions, and retrieves leaderboard data.
- Fisher-Yates shuffle is implemented from scratch.
- Scoring compares submitted answers with correct answers.
- Leaderboard uses custom merge sort from scratch.
- Java writes `output/leaderboard.html` after every submission.
- Includes one JOIN query and one GROUP BY query.
