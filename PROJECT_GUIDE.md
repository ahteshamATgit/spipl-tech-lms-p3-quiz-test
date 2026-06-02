# Project Guide: LMS P3 Quiz / Examination Engine

This document explains the complete project in simple steps. It is written for someone who wants to understand, run, explain, or recreate the project from scratch.

## 1. What This Project Builds

This project is a Java console based quiz / examination engine.

A student enters their name, takes a timed quiz, answers multiple choice questions, sees their score, and the system updates an HTML leaderboard.

The assignment required:

- Java console application
- JDBC database connection
- MySQL database
- HTML leaderboard output
- Fisher-Yates shuffle from scratch
- Scoring algorithm
- Merge sort or quick sort from scratch for leaderboard ranking
- MySQL tables for Question, Option, Submission, Student
- One JOIN query
- One GROUP BY query

This project follows those requirements.

## 2. Tech Stack

- Java
- Maven
- MySQL
- JDBC
- HTML and CSS
- Git and GitHub
- VS Code as IDE

## 3. Dependencies Needed

Install these before running the project:

1. Java JDK
   - JDK 21 or newer is fine.
   - This project was tested with Java 25.

2. Apache Maven
   - Used to compile and run the project.
   - Maven also downloads the MySQL JDBC driver automatically.

3. MySQL Server
   - Used to store students, questions, options, submissions, and answers.

4. VS Code
   - Install "Extension Pack for Java".

5. Git
   - Used to clone and push the project.

Check installation:

```powershell
java -version
mvn -version
git --version
```

## 4. Clone The Project

Open PowerShell or VS Code terminal and run:

```powershell
cd "C:\D drive\Java app"
git clone https://github.com/ahteshamATgit/spipl-tech-lms-p3-quiz-test.git
cd .\spipl-tech-lms-p3-quiz-test
```

Open the folder in VS Code:

```powershell
code .
```

## 5. Project Folder Structure

```text
spipl-tech-lms-p3-quiz-test/
  pom.xml
  README.md
  PROJECT_GUIDE.md
  database/
    schema.sql
    seed.sql
  output/
    leaderboard.html
  src/main/java/com/spipl/quiz/
    Main.java
    algorithm/
      FisherYates.java
      LeaderboardSorter.java
    db/
      DBConnection.java
    html/
      HtmlGenerator.java
    model/
      Option.java
      Question.java
      Student.java
      Submission.java
    service/
      LeaderboardService.java
      QuizService.java
      ScoreResult.java
      ScoringService.java
```

## 6. What Each File Does

### `pom.xml`

This is the Maven configuration file.

It defines:

- Project name
- Java version
- MySQL Connector/J dependency
- Maven command to run `Main.java`

Important dependency:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>9.4.0</version>
</dependency>
```

This allows Java to connect to MySQL using JDBC.

### `database/schema.sql`

This file creates the database and tables.

It creates:

- `quiz_db`
- `students`
- `questions`
- `options`
- `submissions`
- `submission_answers`

It also contains assignment-required sample queries:

- GROUP BY query for questions per category
- JOIN query for submissions with student names

### `database/seed.sql`

This file inserts the initial question bank.

It inserts:

- 20 questions
- 80 options
- 4 options per question
- 1 correct option per question
- Questions across Java, Database, Algorithms, and General categories

### `Main.java`

This is the starting point of the application.

It controls the full quiz flow:

1. Show title
2. Print question category counts
3. Ask student name
4. Load questions from MySQL
5. Pick random questions using Fisher-Yates
6. Start quiz
7. Accept answers
8. Calculate score
9. Save submission
10. Generate leaderboard HTML

### `DBConnection.java`

This file creates the database connection.

Default connection:

```text
jdbc:mysql://localhost:3306/quiz_db
user: root
password: empty
```

If your MySQL has a password, set it in PowerShell:

```powershell
$env:QUIZ_DB_USER="root"
$env:QUIZ_DB_PASSWORD="your_mysql_password"
```

### `Question.java`

Represents one quiz question.

It stores:

- Question ID
- Category
- Difficulty
- Question text
- List of options

It also has a helper method to find an option by label like A, B, C, or D.

### `Option.java`

Represents one option for a question.

It stores:

- Option ID
- Question ID
- Option label
- Option text
- Whether it is correct

### `Student.java`

Represents a student.

It stores:

- Student ID
- Student name

### `Submission.java`

Represents one quiz attempt.

It stores:

- Submission ID
- Student name
- Score
- Total questions
- Percentage
- Time taken
- Submission time

This model is used for leaderboard display.

### `QuizService.java`

This is the main database service.

It handles:

- Loading questions and options from MySQL
- Creating a student
- Saving a submission
- Saving selected answers
- Loading leaderboard data with a JOIN query
- Loading category counts with a GROUP BY query

Important JOIN query:

```sql
SELECT s.id,
       st.name,
       s.score,
       s.total_questions,
       s.percentage,
       s.time_taken_seconds,
       s.submitted_at
FROM submissions s
JOIN students st ON st.id = s.student_id;
```

Important GROUP BY query:

```sql
SELECT category, COUNT(*) AS question_count
FROM questions
GROUP BY category;
```

### `ScoringService.java`

This calculates the score.

Logic:

1. Loop through all quiz questions.
2. Find the selected option for each question.
3. Check if the selected option is correct.
4. Increase score by 1 if correct.
5. Return total score and percentage.

There is no negative marking.

### `ScoreResult.java`

Stores calculated score result.

It contains:

- Score
- Total questions
- Percentage

Percentage formula:

```text
percentage = score * 100 / totalQuestions
```

### `FisherYates.java`

This implements Fisher-Yates shuffle from scratch.

The assignment says not to use:

```java
Collections.shuffle()
```

So this project manually shuffles the questions.

Logic:

1. Start from the last index.
2. Pick a random index from `0` to current index.
3. Swap current item with random item.
4. Move backward.
5. Continue until the list is shuffled.

Code idea:

```java
for (int i = items.size() - 1; i > 0; i--) {
    int randomIndex = random.nextInt(i + 1);
    T temp = items.get(i);
    items.set(i, items.get(randomIndex));
    items.set(randomIndex, temp);
}
```

Why this is good:

- Fair randomization
- No duplicate questions
- Every question has a chance to appear
- No built-in shuffle used

### `LeaderboardSorter.java`

This implements merge sort from scratch.

The assignment says not to use:

```java
Arrays.sort()
```

So this project manually sorts leaderboard submissions.

Sorting rule:

1. Higher score first
2. If score is same, faster time first
3. If both are same, name alphabetically

Example:

```text
Kanchan: 9 marks, 210 seconds
Piyush: 9 marks, 180 seconds
```

Piyush ranks higher because same score but faster time.

Why merge sort:

- Stable and predictable
- Time complexity is O(n log n)
- Easy to explain in viva

### `LeaderboardService.java`

This loads submissions from the database and sorts them using `LeaderboardSorter`.

### `HtmlGenerator.java`

This writes the leaderboard HTML file.

Output file:

```text
output/leaderboard.html
```

The HTML contains:

- Rank
- Name
- Score
- Percentage
- Time taken
- Submission time

## 7. How To Create The Database

Open MySQL 8.0 Command Line Client.

Enter your MySQL password.

Run:

```sql
SOURCE C:\D drive\Java app\spipl-tech-lms-p3-quiz-test\database\schema.sql
```

Then run:

```sql
SOURCE C:\D drive\Java app\spipl-tech-lms-p3-quiz-test\database\seed.sql
```

If MySQL gets stuck at `->`, cancel the current command:

```sql
\c
```

Then verify:

```sql
USE quiz_db;
SELECT COUNT(*) FROM questions;
```

Expected result:

```text
20
```

Verify categories:

```sql
SELECT category, COUNT(*) AS question_count
FROM questions
GROUP BY category;
```

## 8. How To Run The Project

In VS Code terminal:

```powershell
cd "C:\D drive\Java app\spipl-tech-lms-p3-quiz-test"
mvn clean compile
```

If MySQL root has a password, set it:

```powershell
$env:QUIZ_DB_USER="root"
$env:QUIZ_DB_PASSWORD="your_mysql_password"
```

Then run:

```powershell
mvn exec:java
```

## 9. How To Use The App

When the app starts:

```text
=== LMS P3 Quiz / Examination Engine ===
Enter student name:
```

Enter a name:

```text
Kanchan
```

Then the app shows one question at a time.

Answer using:

```text
A
B
C
D
```

After the quiz ends, it shows:

- Score
- Percentage
- Leaderboard path

Example:

```text
Quiz submitted.
Score: 8/10
Percentage: 80.00%
Leaderboard updated: C:\D drive\Java app\spipl-tech-lms-p3-quiz-test\output\leaderboard.html
```

Open this file in browser:

```text
output/leaderboard.html
```

## 10. Full Project Flow

```text
Student enters name
        |
        v
Student is saved in MySQL
        |
        v
Questions are loaded from MySQL
        |
        v
Fisher-Yates shuffle randomizes questions
        |
        v
First 10 questions are selected
        |
        v
Student answers one by one
        |
        v
ScoringService calculates marks
        |
        v
Submission and answers are saved in MySQL
        |
        v
Leaderboard data is loaded using JOIN
        |
        v
Merge sort ranks the leaderboard
        |
        v
HtmlGenerator writes leaderboard.html
```

## 11. How To Build This Project From Scratch

Follow these steps if you want to create the full project by yourself.

### Step 1: Create GitHub Repository

Create an empty GitHub repository.

Example:

```text
spipl-tech-lms-p3-quiz-test
```

Clone it:

```powershell
git clone https://github.com/your-username/spipl-tech-lms-p3-quiz-test.git
cd .\spipl-tech-lms-p3-quiz-test
```

### Step 2: Create Maven Project

Create `pom.xml`.

Add MySQL Connector/J dependency.

Set main class to:

```text
com.spipl.quiz.Main
```

### Step 3: Create Database Scripts

Create:

```text
database/schema.sql
database/seed.sql
```

In `schema.sql`, create:

- `students`
- `questions`
- `options`
- `submissions`
- `submission_answers`

In `seed.sql`, insert:

- 20 questions
- 80 options

### Step 4: Create Model Classes

Create:

- `Student`
- `Question`
- `Option`
- `Submission`

These classes represent database data inside Java.

### Step 5: Create Database Connection

Create `DBConnection.java`.

Use:

```java
DriverManager.getConnection(url, user, password);
```

Keep credentials configurable using environment variables.

### Step 6: Load Questions From MySQL

In `QuizService.java`, write a query that joins questions and options.

Use a `Map<Integer, Question>` so that each question is created once and options are attached to it.

### Step 7: Implement Fisher-Yates

Create `FisherYates.java`.

Do not use `Collections.shuffle`.

Shuffle a copy of the question list and pick the first 10 questions.

### Step 8: Build Console Quiz

In `Main.java`:

- Ask student name
- Show quiz questions
- Accept answer
- Validate A/B/C/D
- Track time taken

### Step 9: Implement Scoring

In `ScoringService.java`:

- Compare selected option ID with correct option ID
- Add one mark for each correct answer
- Calculate percentage

### Step 10: Save Submission

In `QuizService.java`:

- Insert into `submissions`
- Insert every answer into `submission_answers`
- Use transaction so submission and answers save together

### Step 11: Implement Leaderboard Sorting

Create `LeaderboardSorter.java`.

Use merge sort.

Sort by:

1. Score descending
2. Time ascending
3. Name ascending

### Step 12: Generate HTML

Create `HtmlGenerator.java`.

Use Java `StringBuilder`.

Write the final file:

```text
output/leaderboard.html
```

### Step 13: Test End To End

Run:

```powershell
mvn clean compile
mvn exec:java
```

Take a quiz.

Check:

- Score appears
- Data saved in MySQL
- Leaderboard HTML generated

## 12. Important Assignment Rules And Where We Satisfied Them

| Assignment Rule | Where It Is Done |
|---|---|
| Java console app | `Main.java` |
| JDBC | `DBConnection.java`, `QuizService.java` |
| MySQL schema | `database/schema.sql` |
| Seed around 20 questions | `database/seed.sql` |
| Fisher-Yates from scratch | `algorithm/FisherYates.java` |
| No `Collections.shuffle` | `FisherYates.java` uses manual swap |
| Scoring algorithm | `ScoringService.java` |
| Merge sort / quick sort from scratch | `algorithm/LeaderboardSorter.java` |
| No `Arrays.sort` | `LeaderboardSorter.java` uses manual merge sort |
| Console flow | `Main.java` |
| HTML output | `html/HtmlGenerator.java` |
| JOIN query | `QuizService.loadLeaderboardSubmissions()` |
| GROUP BY query | `QuizService.getQuestionCountsByCategory()` |
| Leaderboard tie breaker | `LeaderboardSorter.shouldComeBefore()` |

## 13. Potential Viva / Demo Questions And Answers

### Q1. What is the purpose of this project?

It is an online assessment platform where a student can take a timed multiple choice quiz, get a score, and see a leaderboard.

### Q2. Why did you use Java console instead of web UI?

The assignment specifically asked for Java console plus JDBC plus MySQL. The only HTML part required was the leaderboard output.

### Q3. What is JDBC?

JDBC means Java Database Connectivity. It allows Java code to connect to databases like MySQL, execute SQL queries, and read results.

### Q4. Where is the JDBC connection written?

It is written in:

```text
src/main/java/com/spipl/quiz/db/DBConnection.java
```

### Q5. Which database are you using?

MySQL. The database name is:

```text
quiz_db
```

### Q6. What tables did you create?

The project creates:

- `students`
- `questions`
- `options`
- `submissions`
- `submission_answers`

### Q7. Why do we need a separate options table?

Each question has multiple options. Keeping options in a separate table avoids repeating question data and creates a clean one-to-many relationship.

### Q8. Why do we need `submission_answers`?

It stores the answer chosen for each question in a particular submission. This helps track detailed attempt history, not just final score.

### Q9. How are questions selected randomly?

All questions are loaded from MySQL, then Fisher-Yates shuffle randomizes them, and the first 10 are selected.

### Q10. What is Fisher-Yates shuffle?

Fisher-Yates is an algorithm that shuffles a list fairly by swapping each element with a randomly selected earlier element or itself.

### Q11. Why not use `Collections.shuffle()`?

The assignment specifically said Fisher-Yates must be implemented from scratch, so using `Collections.shuffle()` was not allowed.

### Q12. What is the time complexity of Fisher-Yates?

O(n), because it loops through the list once.

### Q13. How do you ensure no duplicate questions appear?

We shuffle the complete question list and then pick the first 10 items. Since the original list has unique questions and we pick by index, duplicates are not created.

### Q14. How is scoring done?

For each question, the selected option ID is compared with the correct option. If it is correct, score increases by 1.

### Q15. Is there negative marking?

No. The assignment says no negative marking, so wrong answers simply add 0.

### Q16. How is percentage calculated?

```text
percentage = score * 100 / totalQuestions
```

### Q17. How is the leaderboard ranked?

The leaderboard is ranked by:

1. Highest score first
2. If score is same, fastest time first
3. If both are same, name alphabetically

### Q18. Which sorting algorithm did you implement?

Merge sort.

### Q19. Why did you choose merge sort?

Merge sort has predictable O(n log n) time complexity and is easier to explain clearly. It divides the list, sorts both halves, and merges them back.

### Q20. Why not use `Arrays.sort()`?

The assignment required merge sort or quick sort from scratch, so built-in sort methods were avoided.

### Q21. What is the time complexity of merge sort?

O(n log n).

### Q22. What is the space complexity of merge sort?

O(n), because extra lists are created during merging.

### Q23. Where is merge sort written?

```text
src/main/java/com/spipl/quiz/algorithm/LeaderboardSorter.java
```

### Q24. Where is Fisher-Yates written?

```text
src/main/java/com/spipl/quiz/algorithm/FisherYates.java
```

### Q25. Where is scoring written?

```text
src/main/java/com/spipl/quiz/service/ScoringService.java
```

### Q26. Where is the HTML leaderboard created?

```text
src/main/java/com/spipl/quiz/html/HtmlGenerator.java
```

### Q27. What is the output file?

```text
output/leaderboard.html
```

### Q28. What JOIN query did you use?

The leaderboard query joins submissions with students:

```sql
SELECT s.id,
       st.name,
       s.score,
       s.total_questions,
       s.percentage,
       s.time_taken_seconds,
       s.submitted_at
FROM submissions s
JOIN students st ON st.id = s.student_id;
```

### Q29. What GROUP BY query did you use?

The category count query:

```sql
SELECT category, COUNT(*) AS question_count
FROM questions
GROUP BY category;
```

### Q30. What happens after the quiz is submitted?

The app calculates score, saves the submission and answers in MySQL, loads all submissions, sorts the leaderboard, and writes `leaderboard.html`.

### Q31. What happens if two students get the same score?

The student who took less time gets the higher rank.

### Q32. What happens if the timer expires?

The quiz auto-submits. Answers already entered are scored, and unanswered questions count as incorrect.

### Q33. How is the timer handled?

The app stores the start time using `Instant.now()` and compares current time with the quiz end time.

### Q34. Why use Maven?

Maven makes it easier to compile, run, and manage dependencies like MySQL Connector/J.

### Q35. What command runs the app?

```powershell
mvn exec:java
```

### Q36. What command compiles the app?

```powershell
mvn clean compile
```

### Q37. Why are environment variables used for DB username and password?

They avoid hardcoding passwords in Java files. This is cleaner and safer.

### Q38. How do you set MySQL password in PowerShell?

```powershell
$env:QUIZ_DB_USER="root"
$env:QUIZ_DB_PASSWORD="your_mysql_password"
```

### Q39. What is the main class?

```text
com.spipl.quiz.Main
```

### Q40. How can this project be improved?

Possible improvements:

- Add admin UI
- Add difficulty-wise question picking
- Add category-wise score breakdown
- Add review screen with correct answers
- Add login system
- Add better timer handling with non-blocking input

## 14. Common Errors And Fixes

### Error: `Access denied for user 'root'@'localhost'`

Reason:

The Java app tried to connect without the correct MySQL password.

Fix:

```powershell
$env:QUIZ_DB_USER="root"
$env:QUIZ_DB_PASSWORD="your_mysql_password"
mvn exec:java
```

### Error: MySQL prompt shows `->`

Reason:

MySQL thinks the command is incomplete.

Fix:

```sql
\c
```

Then type the command again.

### Error: `Unknown command '\D'`

Reason:

The file path was typed directly without `SOURCE`.

Wrong:

```sql
C:\D drive\Java app\...
```

Correct:

```sql
SOURCE C:\D drive\Java app\spipl-tech-lms-p3-quiz-test\database\schema.sql
```

### Error: Maven not recognized

Reason:

Maven is not added to PATH.

Fix:

Add Maven `bin` folder to Windows PATH.

Example:

```text
C:\Program Files\Apache\apache-maven-3.9.16\bin
```

### Error: Java not recognized

Reason:

Java JDK `bin` folder is not added to PATH.

Fix:

Add:

```text
C:\Program Files\Java\jdk-25.0.3\bin
```

## 15. Demo Script

Use this flow during demo:

1. Show `schema.sql` and explain the tables.
2. Show `seed.sql` and explain seeded questions.
3. Show `FisherYates.java` and explain random selection.
4. Show `ScoringService.java` and explain scoring.
5. Show `LeaderboardSorter.java` and explain merge sort.
6. Show `QuizService.java` and explain JDBC, JOIN, GROUP BY.
7. Run the app using `mvn exec:java`.
8. Enter a student name.
9. Answer 10 questions.
10. Show final score.
11. Open `output/leaderboard.html`.
12. Explain ranking by score and time.

## 16. Final Summary

This project satisfies the core assignment by combining Java OOP, JDBC, MySQL, algorithms, and HTML output.

The most important parts to understand for viva are:

- How JDBC connects Java to MySQL
- How questions are loaded from the database
- How Fisher-Yates randomizes questions
- How scoring compares selected answers with correct answers
- How merge sort ranks leaderboard entries
- How Java writes the HTML leaderboard

If you can explain these six parts clearly, you can defend the project confidently.
