# SQA Quiz System

A console-based MCQ quiz application written in Java (Gradle). Admins build a question bank of SQA (Software Quality Assurance) questions; students take a randomized 10-question exam and get a graded result.

## Features

- **Login** using `users.json` (roles: `admin`, `student`), 3 attempts allowed.
- **Admin:** keeps adding MCQs (question, 4 options, answer key 1–4) until `q` is pressed. Questions are saved to `quiz.json`.
- **Student:** gets 10 random questions from the bank, 1 mark each, no negative marking. Wrong or invalid input = 0 marks. The answer key is never shown.
- **Result messages**
  | Marks | Message |
  |---|---|
  | 8 – 10 | Excellent! You have got [marks] out of 10 |
  | 5 – 7 | Good. You have got [marks] out of 10 |
  | 2 – 4 | Very poor! You have got [marks] out of 10 |
  | 0 – 1 | Very sorry you are failed. You have got [marks] out of 10 |
- `quiz.json` ships with **32 SQA questions**.
- No external libraries: includes its own small JSON reader/writer.

## Project structure

```
├── build.gradle / settings.gradle
├── users.json        # login accounts
├── quiz.json         # question bank (32 SQA MCQs)
└── src/main/java/quiz/
    ├── Main.java      # login, admin flow, student flow
    ├── Storage.java   # reads/writes users.json & quiz.json
    ├── Json.java      # minimal JSON parser/writer
    ├── Question.java
    └── User.java
```

## How to run

Requires JDK 11+ and Gradle.

```bash
gradle run --console=plain
```

Or without Gradle:

```bash
mkdir out && javac -d out src/main/java/quiz/*.java
java -cp out quiz.Main
```

Run from the project root so `users.json` and `quiz.json` are found.

### Default accounts (`users.json`)

| Username | Password | Role |
|---|---|---|
| admin | 1234 | admin |
| salman | 1234 | student |

## Sample run – admin

```
System:> Enter your username
User:> admin
System:> Enter password
User:> 1234
System:> Welcome admin! Please create new questions in the question bank.
System:> Input your question
Admin:> Which is not part of system testing?
System: Input option 1:
Admin: Regression Testing
System: Input option 2:
Admin: Sanity Testing
System: Input option 3:
Admin: Load Testing
System: Input option 4:
Admin: Unit Testing
System: What is the answer key?
Admin: 4
System:> Saved successfully! Do you want to add more questions? (press s for start and q for quit)
User:> q
```

## Sample run – student

```
System:> Enter your username
User:> salman
System:> Enter password
User:> 1234
System:> Welcome salman to the quiz! We will throw you 10 questions. Each MCQ mark is 1 and no negative marking. Are you ready? Press 's' to start.
User:> s

[Question 1] Which is whitebox testing technique?
1. Equivalence Partitioning
2. Boundary Value Analysis
3. Statement Coverage
4. Adhoc Testing
Student:> 3
...
System:> Excellent! You have got 9 out of 10

System:> Would you like to start again? press s for start or q for quit
```

## Demo video

> 📹 **Add your recorded video here** (admin + student run), e.g. upload it to the repo or YouTube and link it:
>
> `[Watch the demo](https://...)`

## .gitignore

`.idea/`, `.gradle/`, `gradle/`, `build/` and compiled files are excluded.
