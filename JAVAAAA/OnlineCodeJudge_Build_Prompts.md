# Online Code Judge — Java Backend Build Prompts
# ══════════════════════════════════════════════════════════
# 5 prompts total. Run in ORDER. Never skip one.
# Goal: Full Java + MySQL + HTML/CSS/JS Online Code Judge
# Stack: Plain Java (JDK) | MySQL | JDBC | HTML/CSS/JS
# Folder: JAVAAAA/ (open in VS Code with Claude Code)
# Demo: Teacher ko end-to-end dikhana hai kal
# ══════════════════════════════════════════════════════════

---

## ★★★ MASTER CONTEXT — Paste this at the TOP of EVERY prompt ★★★

```
PROJECT: Online Code Judge — Java + MySQL + HTML Frontend
STACK: Plain Java (JDK only, no Spring/Maven) + MySQL + JDBC + HTML/CSS/JS

RESPONSE FORMAT (every API must return JSON like this):
  Success → { "success": true,  "message": "...", "data": { ... } }
  Error   → { "success": false, "message": "...", "error": "..."  }

KEY RULES:
1. ALL Java code must be BEGINNER FRIENDLY
   - Simple variable names, no complex patterns
   - Every method must have a comment explaining what it does
   - No lambdas, no streams — use simple for loops
2. NO frameworks — plain Java JDK only
3. Use com.sun.net.httpserver.HttpServer (already in JDK, no extra JAR)
4. MySQL via JDBC — use mysql-connector-j JAR in lib/ folder
5. ExecutionEngine writes code to Temp.java → compiles → runs → captures output
6. Test cases stored in MySQL — fetched per question at runtime
7. Verdict logic: trim() both strings then compare exactly
8. 5 possible verdicts only:
   - "Accepted"              → all test cases passed
   - "Wrong Answer"          → output didn't match expected
   - "Compilation Error"     → javac gave error
   - "Runtime Error"         → program crashed / threw exception
   - "Time Limit Exceeded"   → ran more than 2 seconds

FOLDER STRUCTURE (JAVAAAA/ folder):
JAVAAAA/
├── src/
│   └── com/
│       └── judge/
│           ├── main/
│           │   └── Main.java               → entry point, starts server
│           ├── model/
│           │   ├── ExecutionResult.java    → stores output, error, time taken
│           │   ├── Submission.java         → stores code, questionId, verdict
│           │   └── TestCase.java           → stores input, expectedOutput
│           ├── service/
│           │   ├── ExecutionEngine.java    → compile + run user code
│           │   └── SubmissionService.java  → get test cases, run all, compare
│           ├── controller/
│           │   ├── JudgeController.java    → handles submit + getQuestion logic
│           │   └── ApiServer.java          → HTTP server on port 8080
│           └── db/
│               ├── DatabaseConnection.java → gives MySQL connection
│               ├── QuestionDAO.java        → read questions from DB
│               ├── TestCaseDAO.java        → read test cases from DB
│               └── SubmissionDAO.java      → save submissions to DB
├── lib/
│   └── mysql-connector-j-8.x.x.jar        → download from MySQL website
├── index.html                              → frontend (already exists, improve it)
├── style.css                               → CSS (already exists, improve it)
└── script.js                              → JS (already exists, improve it)

MYSQL DATABASE:
  host     = localhost
  port     = 3306
  database = online_judge
  username = root
  password = (user fills this in DatabaseConnection.java)

DEMO FLOW (kal teacher ko dikhana hai exactly this):
  1. Run Main.java → server starts at http://localhost:8080
  2. Open index.html in browser
  3. Questions load from DB into dropdown
  4. Select "Two Sum" → problem description shows
  5. Write Java code in textarea
  6. Click Submit
  7. Backend compiles code → runs against test cases from DB
  8. CORRECT CODE  → "✅ Accepted — 3/3 test cases passed"
  9. WRONG ANSWER  → "❌ Wrong Answer — Test Case 2 failed
                        Expected: [0, 1]
                        Got:      [1, 0]"
  10. COMPILE ERROR → "🔴 Compilation Error:
                        Temp.java:3: error: ';' expected"
  11. INFINITE LOOP → "⏱️ Time Limit Exceeded (limit: 2 seconds)"
```

---
---

# ══════════════════════════════════════════════════════════
# PROMPT 1 — Project Setup + MySQL Schema + DB Verify
# ══════════════════════════════════════════════════════════
# After this prompt verify:
#   MySQL: online_judge database created
#   MySQL: 3 tables visible — questions, test_cases, submissions
#   MySQL: questions table has 3 sample questions
#   MySQL: test_cases table has 9 rows (3 per question)
#   Folder: JAVAAAA/ structure created with empty placeholder files

[Paste MASTER CONTEXT above this line]

You are helping a second-year B.Tech student build an Online Code Judge in plain Java.
Write beginner-friendly code with comments on every method.

TASK: Create the full folder structure + MySQL schema + seed data.

## STEP A — Create Folder Structure

Create exactly this folder layout inside JAVAAAA/:

```
JAVAAAA/
├── src/com/judge/main/Main.java
├── src/com/judge/model/ExecutionResult.java
├── src/com/judge/model/Submission.java
├── src/com/judge/model/TestCase.java
├── src/com/judge/service/ExecutionEngine.java
├── src/com/judge/service/SubmissionService.java
├── src/com/judge/controller/JudgeController.java
├── src/com/judge/controller/ApiServer.java
├── src/com/judge/db/DatabaseConnection.java
├── src/com/judge/db/QuestionDAO.java
├── src/com/judge/db/TestCaseDAO.java
├── src/com/judge/db/SubmissionDAO.java
├── lib/   (empty folder — user will place JDBC JAR here)
├── index.html   (keep existing file, do not overwrite)
├── style.css    (keep existing file, do not overwrite)
└── script.js    (keep existing file, do not overwrite)
```

All .java files should be EMPTY with just the correct package declaration for now.
Example: src/com/judge/main/Main.java should just have:
```java
package com.judge.main;
// will be filled in later prompts
```

## STEP B — MySQL Schema

Tell the user to open MySQL Workbench (or any MySQL client) and run this SQL:

```sql
-- Step 1: Create database
CREATE DATABASE IF NOT EXISTS online_judge;
USE online_judge;

-- Step 2: questions table
-- Stores each coding problem
CREATE TABLE questions (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    difficulty  ENUM('Easy', 'Medium', 'Hard') DEFAULT 'Easy',
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Step 3: test_cases table
-- Each question has multiple test cases
-- input = what we pass to the program (can be empty for problems with no input)
-- expected_output = what the program MUST print
CREATE TABLE test_cases (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    question_id     INT NOT NULL,
    input           TEXT,
    expected_output TEXT NOT NULL,
    is_sample       BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

-- Step 4: submissions table
-- Every time user clicks Submit, we save the result here
CREATE TABLE submissions (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    question_id  INT NOT NULL,
    code         TEXT NOT NULL,
    verdict      VARCHAR(50) NOT NULL,
    output       TEXT,
    error_msg    TEXT,
    time_taken   BIGINT DEFAULT 0,
    submitted_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (question_id) REFERENCES questions(id)
);
```

## STEP C — Seed Data (Sample Questions + Test Cases)

Run this SQL to add 3 sample questions with 3 test cases each:

```sql
USE online_judge;

-- ─── Question 1: Hello World (Easy) ───
-- No input needed. Program must print: Hello, World!
INSERT INTO questions (title, description, difficulty) VALUES (
    'Hello World',
    'Write a Java program that prints exactly: Hello, World!\n\nNote: No input is given. Just print the output.',
    'Easy'
);

-- 3 test cases for Hello World (all same — no input, same output)
INSERT INTO test_cases (question_id, input, expected_output, is_sample) VALUES
(1, '', 'Hello, World!', TRUE),
(1, '', 'Hello, World!', TRUE),
(1, '', 'Hello, World!', TRUE);

-- ─── Question 2: Sum of Two Numbers (Easy) ───
-- Input: two numbers on one line (e.g., "3 5")
-- Output: their sum (e.g., "8")
INSERT INTO questions (title, description, difficulty) VALUES (
    'Sum of Two Numbers',
    'Given two integers A and B on one line, print their sum.\n\nInput:  3 5\nOutput: 8',
    'Easy'
);

INSERT INTO test_cases (question_id, input, expected_output, is_sample) VALUES
(2, '3 5',    '8',   TRUE),
(2, '10 20',  '30',  TRUE),
(2, '-5 15',  '10',  TRUE);

-- ─── Question 3: Even or Odd (Easy) ───
-- Input: one number
-- Output: "Even" or "Odd"
INSERT INTO questions (title, description, difficulty) VALUES (
    'Even or Odd',
    'Given a number N, print Even if it is even, otherwise print Odd.\n\nInput:  4\nOutput: Even',
    'Easy'
);

INSERT INTO test_cases (question_id, input, expected_output, is_sample) VALUES
(3, '4',  'Even', TRUE),
(3, '7',  'Odd',  TRUE),
(3, '0',  'Even', TRUE);
```

## STEP D — DB Verification Checklist

After running the SQL, verify in MySQL Workbench:

```
online_judge database → 3 tables visible:
  ✅ questions   → 3 rows
  ✅ test_cases  → 9 rows (3 per question)
  ✅ submissions → 0 rows (empty, will fill when code is submitted)

Check questions table:
  id=1 | title=Hello World        | difficulty=Easy
  id=2 | title=Sum of Two Numbers | difficulty=Easy
  id=3 | title=Even or Odd        | difficulty=Easy

Check test_cases table:
  question_id=1 → 3 rows with expected_output='Hello, World!'
  question_id=2 → 3 rows with expected_output 8, 30, 10
  question_id=3 → 3 rows with expected_output Even, Odd, Even
```

## STEP E — Download JDBC Driver

Tell user to:
```
1. Go to: https://dev.mysql.com/downloads/connector/j/
2. Select: Platform Independent → ZIP
3. Download and extract
4. Copy the file: mysql-connector-j-8.x.x.jar
5. Paste it inside: JAVAAAA/lib/ folder
```

## CHECKLIST — Before moving to Prompt 2:
- [ ] JAVAAAA/ folder structure created with all empty .java files
- [ ] MySQL: `online_judge` database created
- [ ] MySQL: 3 tables visible (questions, test_cases, submissions)
- [ ] MySQL: questions table → 3 rows
- [ ] MySQL: test_cases table → 9 rows
- [ ] mysql-connector-j JAR placed in lib/ folder

---

# ══════════════════════════════════════════════════════════
# PROMPT 2 — Model Classes + ExecutionEngine
# ══════════════════════════════════════════════════════════
# After this prompt verify:
#   Compile all 4 files → no errors
#   ExecutionEngine manually tested with Hello World code → prints output

[Paste MASTER CONTEXT above this line]

TASK: Write all 3 Model classes + ExecutionEngine.java
All code must be beginner-friendly with comments on every method.

## STEP A — model/TestCase.java

```java
package com.judge.model;

/**
 * TestCase represents one test case stored in the database.
 * It has an input to give to the program, and the expected output.
 */
public class TestCase {

    private int id;
    private int questionId;
    private String input;           // what we feed into the program
    private String expectedOutput;  // what the program SHOULD print
    private boolean isSample;

    // Constructor
    public TestCase(int id, int questionId, String input, String expectedOutput, boolean isSample) {
        this.id = id;
        this.questionId = questionId;
        this.input = input;
        this.expectedOutput = expectedOutput;
        this.isSample = isSample;
    }

    // Getters — used to read values from this object
    public int getId()                 { return id; }
    public int getQuestionId()         { return questionId; }
    public String getInput()           { return input; }
    public String getExpectedOutput()  { return expectedOutput; }
    public boolean isSample()          { return isSample; }
}
```

## STEP B — model/ExecutionResult.java

```java
package com.judge.model;

/**
 * ExecutionResult stores what happened when we ran the user's code.
 * output      = what the program printed
 * error       = compiler error or runtime exception message
 * timeTakenMs = how many milliseconds the program took to run
 */
public class ExecutionResult {

    private String output;      // program's actual printed output
    private String error;       // error message if something went wrong
    private long timeTakenMs;   // time in milliseconds

    // Constructor
    public ExecutionResult(String output, String error, long timeTakenMs) {
        this.output = output;
        this.error = error;
        this.timeTakenMs = timeTakenMs;
    }

    // Check if the execution had any error
    public boolean hasError() {
        return error != null && !error.trim().isEmpty();
    }

    // Getters
    public String getOutput()       { return output; }
    public String getError()        { return error; }
    public long getTimeTakenMs()    { return timeTakenMs; }
}
```

## STEP C — model/Submission.java

```java
package com.judge.model;

/**
 * Submission represents one attempt by the user to solve a question.
 * It holds the code they wrote, and the result after we judge it.
 */
public class Submission {

    private int questionId;        // which question they tried
    private String code;           // the Java code they submitted
    private String verdict;        // result: Accepted / Wrong Answer / etc.
    private String output;         // actual output from their code
    private String errorMessage;   // error if any
    private long timeTakenMs;      // how long it took

    // Constructor — created when user submits code
    public Submission(int questionId, String code) {
        this.questionId = questionId;
        this.code = code;
    }

    // Setters — used to fill in results after execution
    public void setVerdict(String verdict)          { this.verdict = verdict; }
    public void setOutput(String output)            { this.output = output; }
    public void setErrorMessage(String errorMessage){ this.errorMessage = errorMessage; }
    public void setTimeTakenMs(long timeTakenMs)    { this.timeTakenMs = timeTakenMs; }

    // Getters
    public int getQuestionId()       { return questionId; }
    public String getCode()          { return code; }
    public String getVerdict()       { return verdict; }
    public String getOutput()        { return output; }
    public String getErrorMessage()  { return errorMessage; }
    public long getTimeTakenMs()     { return timeTakenMs; }
}
```

## STEP D — service/ExecutionEngine.java

This is the CORE of the project. It takes user code as a String, writes it to a
temp file, compiles it using javac, runs it, and returns the output.

```java
package com.judge.service;

import com.judge.model.ExecutionResult;
import java.io.*;
import java.util.concurrent.TimeUnit;

/**
 * ExecutionEngine is responsible for:
 * 1. Writing user code to a temporary file (Temp.java)
 * 2. Compiling it using javac command
 * 3. Running it using java command
 * 4. Capturing the output or error
 * 5. Deleting temp files after execution
 *
 * Think of it like: you are the teacher who takes a student's paper,
 * grades it on the computer, and gives back the result.
 */
public class ExecutionEngine {

    // The temp file name — user's class must be named "Temp"
    private static final String FILE_NAME = "Temp.java";
    private static final String CLASS_NAME = "Temp";

    // Maximum time we allow the program to run (2 seconds)
    private static final long TIMEOUT_SECONDS = 2;

    /**
     * Main method — takes user code and input, returns ExecutionResult.
     *
     * @param code  The Java code string submitted by user
     * @param input The input to feed into the program (can be empty string)
     * @return      ExecutionResult with output, error, and time taken
     */
    public ExecutionResult execute(String code, String input) {

        // Record the start time so we can calculate how long it ran
        long startTime = System.currentTimeMillis();

        // ── STEP 1: Write the code to Temp.java ──
        try {
            FileWriter writer = new FileWriter(FILE_NAME);
            writer.write(code);
            writer.close();
        } catch (IOException e) {
            // If we can't even write the file, return an error
            return new ExecutionResult("", "File write error: " + e.getMessage(), 0);
        }

        // ── STEP 2: Compile the code using javac ──
        // ProcessBuilder runs a terminal command from inside Java
        ProcessBuilder compileCommand = new ProcessBuilder("javac", FILE_NAME);
        compileCommand.redirectErrorStream(true); // merge error output with normal output

        StringBuilder compileOutput = new StringBuilder();

        try {
            Process compileProcess = compileCommand.start();

            // Wait max 2 seconds for compilation to finish
            boolean finished = compileProcess.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            if (!finished) {
                compileProcess.destroy();
                return new ExecutionResult("", "Compilation Timed Out", 0);
            }

            // Read compiler output (this will have error messages if compilation failed)
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(compileProcess.getInputStream())
            );
            String line;
            while ((line = reader.readLine()) != null) {
                compileOutput.append(line).append("\n");
            }
            reader.close();

            // exitValue() == 0 means success, anything else means compile error
            if (compileProcess.exitValue() != 0) {
                // Return the compiler error message to user
                return new ExecutionResult("", compileOutput.toString().trim(), 0);
            }

        } catch (IOException | InterruptedException e) {
            return new ExecutionResult("", "Compilation failed: " + e.getMessage(), 0);
        }

        // ── STEP 3: Run the compiled class using java command ──
        ProcessBuilder runCommand = new ProcessBuilder("java", CLASS_NAME);
        runCommand.redirectErrorStream(true); // merge runtime errors into output

        StringBuilder runOutput = new StringBuilder();

        try {
            Process runProcess = runCommand.start();

            // ── STEP 3a: Feed the input to the program (like typing in terminal) ──
            if (input != null && !input.trim().isEmpty()) {
                // Write the input into the program's stdin (keyboard input)
                OutputStream stdin = runProcess.getOutputStream();
                stdin.write(input.getBytes());
                stdin.flush();
                stdin.close();
            }

            // ── STEP 3b: Wait max 2 seconds for program to finish ──
            boolean finished = runProcess.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            if (!finished) {
                // Program is still running after 2 seconds → infinite loop
                runProcess.destroy();
                long timeTaken = System.currentTimeMillis() - startTime;
                return new ExecutionResult("", "Time Limit Exceeded", timeTaken);
            }

            // ── STEP 3c: Read the program's output ──
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(runProcess.getInputStream())
            );
            String line;
            while ((line = reader.readLine()) != null) {
                runOutput.append(line).append("\n");
            }
            reader.close();

            long timeTaken = System.currentTimeMillis() - startTime;

            // exitValue() == 0 means program ran without crash
            if (runProcess.exitValue() == 0) {
                // Trim trailing newlines from output before returning
                return new ExecutionResult(runOutput.toString().trim(), "", timeTaken);
            } else {
                // Program crashed (NullPointerException, ArrayIndexOutOfBounds, etc.)
                return new ExecutionResult("", "Runtime Error: " + runOutput.toString().trim(), timeTaken);
            }

        } catch (IOException | InterruptedException e) {
            return new ExecutionResult("", "Execution failed: " + e.getMessage(), 0);
        } finally {
            // ── STEP 4: Always delete temp files after execution ──
            // (whether success or failure — clean up every time)
            deleteFile(FILE_NAME);
            deleteFile(CLASS_NAME + ".class");
        }
    }

    /**
     * Helper method to delete a file safely.
     * Won't crash even if file doesn't exist.
     */
    private void deleteFile(String fileName) {
        File f = new File(fileName);
        if (f.exists()) {
            f.delete();
        }
    }
}
```

## STEP E — Quick Manual Test (no DB needed yet)

Add this temporary main method inside ExecutionEngine.java to test it works:

```java
// Temporary test — add inside ExecutionEngine class, remove later
public static void main(String[] args) {

    ExecutionEngine engine = new ExecutionEngine();

    // Test 1: Hello World (correct code)
    String helloCode =
        "public class Temp {\n" +
        "    public static void main(String[] args) {\n" +
        "        System.out.println(\"Hello, World!\");\n" +
        "    }\n" +
        "}";

    ExecutionResult result1 = engine.execute(helloCode, "");
    System.out.println("=== Test 1: Hello World ===");
    System.out.println("Output: " + result1.getOutput());
    System.out.println("Error:  " + result1.getError());

    // Test 2: Code with a syntax error
    String badCode = "public class Temp { public static void main(String[] args) { int x = }";
    ExecutionResult result2 = engine.execute(badCode, "");
    System.out.println("\n=== Test 2: Syntax Error ===");
    System.out.println("Error: " + result2.getError());

    // Test 3: Infinite loop (should say Time Limit Exceeded)
    String loopCode =
        "public class Temp {\n" +
        "    public static void main(String[] args) {\n" +
        "        while(true) {}\n" +
        "    }\n" +
        "}";
    ExecutionResult result3 = engine.execute(loopCode, "");
    System.out.println("\n=== Test 3: Infinite Loop ===");
    System.out.println("Error: " + result3.getError());
}
```

Compile and run this to verify:
```bash
# Compile
javac src/com/judge/model/ExecutionResult.java
javac -cp src src/com/judge/service/ExecutionEngine.java

# Run the test
java -cp src com.judge.service.ExecutionEngine
```

Expected output:
```
=== Test 1: Hello World ===
Output: Hello, World!
Error:

=== Test 2: Syntax Error ===
Error: Temp.java:1: error: ...

=== Test 3: Infinite Loop ===
Error: Time Limit Exceeded
```

After verifying, REMOVE the temporary main() method from ExecutionEngine.java.

## CHECKLIST — Before moving to Prompt 3:
- [ ] All 3 model classes compile without errors
- [ ] ExecutionEngine.java compiles without errors
- [ ] Manual test: Hello World → Output: "Hello, World!"
- [ ] Manual test: Bad code → shows compile error message
- [ ] Manual test: Infinite loop → shows "Time Limit Exceeded"
- [ ] Temporary main() removed from ExecutionEngine.java

---

# ══════════════════════════════════════════════════════════
# PROMPT 3 — JDBC Layer (DatabaseConnection + All 3 DAOs)
# ══════════════════════════════════════════════════════════
# After this prompt verify:
#   DatabaseConnection: connects to MySQL, prints "Connected!"
#   QuestionDAO: fetches all 3 questions, prints titles
#   TestCaseDAO: fetches test cases for question_id=2, prints expected outputs
#   SubmissionDAO: saves one test submission, visible in MySQL

[Paste MASTER CONTEXT above this line]

TASK: Write all 4 DB files. Beginner-friendly with full comments.
MySQL JDBC driver is in lib/mysql-connector-j-8.x.x.jar

IMPORTANT: User must update password in DatabaseConnection.java.

## STEP A — db/DatabaseConnection.java

```java
package com.judge.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection gives us a connection to the MySQL database.
 *
 * Think of it like dialing a phone number to reach the database.
 * Every time we need to talk to the database, we get a connection here.
 */
public class DatabaseConnection {

    // ─── UPDATE THESE TO MATCH YOUR MYSQL SETUP ───
    private static final String URL      = "jdbc:mysql://localhost:3306/online_judge";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "your_mysql_password_here"; // ← CHANGE THIS

    /**
     * Returns a live connection to the MySQL database.
     * Call this whenever you need to run a SQL query.
     *
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    /**
     * Quick test to check if DB connection works.
     * Run this once to confirm everything is set up correctly.
     */
    public static void main(String[] args) {
        System.out.println("Trying to connect to MySQL...");
        try {
            Connection conn = getConnection();
            if (conn != null) {
                System.out.println("✅ Connected to MySQL successfully!");
                conn.close();
            }
        } catch (SQLException e) {
            System.out.println("❌ Connection FAILED: " + e.getMessage());
            System.out.println("Fix: Check your MySQL password in DatabaseConnection.java");
        }
    }
}
```

## STEP B — db/QuestionDAO.java

```java
package com.judge.db;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

/**
 * QuestionDAO talks to the 'questions' table in MySQL.
 * DAO = Data Access Object — it's just a helper class for DB queries.
 *
 * Think of it like a librarian:
 * You ask for a book (question), it goes to the shelf (DB) and brings it back.
 */
public class QuestionDAO {

    /**
     * Get ALL questions from the database.
     * Returns a list of Maps — each Map is one question's data.
     * We use Map instead of a Question class to keep it simple.
     *
     * @return List of question maps with keys: id, title, description, difficulty
     */
    public List<Map<String, String>> getAllQuestions() {
        // This list will hold all questions we find
        List<Map<String, String>> questions = new ArrayList<>();

        // SQL query to get all questions
        String sql = "SELECT id, title, description, difficulty FROM questions ORDER BY id ASC";

        try {
            // Get a connection, then run the query
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            // rs.next() moves to the next row — like scrolling down a spreadsheet
            while (rs.next()) {
                Map<String, String> question = new HashMap<>();
                question.put("id",          String.valueOf(rs.getInt("id")));
                question.put("title",       rs.getString("title"));
                question.put("description", rs.getString("description"));
                question.put("difficulty",  rs.getString("difficulty"));
                questions.add(question);
            }

            // Always close after use — like hanging up the phone
            rs.close();
            stmt.close();
            conn.close();

        } catch (SQLException e) {
            System.out.println("Error fetching questions: " + e.getMessage());
        }

        return questions;
    }

    /**
     * Get ONE question by its ID.
     *
     * @param questionId  The question's ID number
     * @return Map with question data, or null if not found
     */
    public Map<String, String> getQuestionById(int questionId) {
        Map<String, String> question = null;

        // Use ? as a placeholder — safer than putting id directly in SQL
        String sql = "SELECT id, title, description, difficulty FROM questions WHERE id = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, questionId); // fills the ? with questionId

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) { // if a row was found
                question = new HashMap<>();
                question.put("id",          String.valueOf(rs.getInt("id")));
                question.put("title",       rs.getString("title"));
                question.put("description", rs.getString("description"));
                question.put("difficulty",  rs.getString("difficulty"));
            }

            rs.close();
            pstmt.close();
            conn.close();

        } catch (SQLException e) {
            System.out.println("Error fetching question by id: " + e.getMessage());
        }

        return question;
    }
}
```

## STEP C — db/TestCaseDAO.java

```java
package com.judge.db;

import com.judge.model.TestCase;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * TestCaseDAO talks to the 'test_cases' table in MySQL.
 * Given a question ID, it fetches all the test cases for that question.
 */
public class TestCaseDAO {

    /**
     * Get all test cases for a specific question.
     *
     * Example: getTestCases(2) → returns all 3 test cases for "Sum of Two Numbers"
     *
     * @param questionId The question's ID
     * @return List of TestCase objects
     */
    public List<TestCase> getTestCases(int questionId) {
        List<TestCase> testCases = new ArrayList<>();

        String sql = "SELECT id, question_id, input, expected_output, is_sample " +
                     "FROM test_cases WHERE question_id = ? ORDER BY id ASC";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, questionId);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                TestCase tc = new TestCase(
                    rs.getInt("id"),
                    rs.getInt("question_id"),
                    rs.getString("input"),
                    rs.getString("expected_output"),
                    rs.getBoolean("is_sample")
                );
                testCases.add(tc);
            }

            rs.close();
            pstmt.close();
            conn.close();

        } catch (SQLException e) {
            System.out.println("Error fetching test cases: " + e.getMessage());
        }

        return testCases;
    }
}
```

## STEP D — db/SubmissionDAO.java

```java
package com.judge.db;

import com.judge.model.Submission;
import java.sql.*;

/**
 * SubmissionDAO saves every submission to the 'submissions' table.
 * This way, teacher can see all past submissions in MySQL.
 */
public class SubmissionDAO {

    /**
     * Save a submission result to the database.
     * Called after every judge run — success or failure.
     *
     * @param submission The Submission object with all results filled in
     */
    public void saveSubmission(Submission submission) {

        String sql = "INSERT INTO submissions " +
                     "(question_id, code, verdict, output, error_msg, time_taken) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);

            pstmt.setInt(1,    submission.getQuestionId());
            pstmt.setString(2, submission.getCode());
            pstmt.setString(3, submission.getVerdict());
            pstmt.setString(4, submission.getOutput());
            pstmt.setString(5, submission.getErrorMessage());
            pstmt.setLong(6,   submission.getTimeTakenMs());

            pstmt.executeUpdate(); // actually runs the INSERT query

            pstmt.close();
            conn.close();

            System.out.println("Submission saved to DB — verdict: " + submission.getVerdict());

        } catch (SQLException e) {
            System.out.println("Error saving submission: " + e.getMessage());
        }
    }
}
```

## STEP E — How to Compile with JDBC JAR

Tell user: when compiling files that use the DB, add the JAR to classpath with -cp flag:

```bash
# On Windows:
javac -cp "lib/mysql-connector-j-8.x.x.jar;src" src/com/judge/db/DatabaseConnection.java

# On Mac/Linux:
javac -cp "lib/mysql-connector-j-8.x.x.jar:src" src/com/judge/db/DatabaseConnection.java

# Run DatabaseConnection test:
# Windows:
java -cp "lib/mysql-connector-j-8.x.x.jar;src" com.judge.db.DatabaseConnection

# Mac/Linux:
java -cp "lib/mysql-connector-j-8.x.x.jar:src" com.judge.db.DatabaseConnection
```

Expected output: `✅ Connected to MySQL successfully!`

## CHECKLIST — Before moving to Prompt 4:
- [ ] Password updated in DatabaseConnection.java
- [ ] DatabaseConnection test → "✅ Connected to MySQL successfully!"
- [ ] QuestionDAO compiles with JDBC JAR
- [ ] TestCaseDAO compiles with JDBC JAR
- [ ] SubmissionDAO compiles with JDBC JAR

---

# ══════════════════════════════════════════════════════════
# PROMPT 4 — SubmissionService + JudgeController + ApiServer + Main
# ══════════════════════════════════════════════════════════
# After this prompt verify:
#   Server starts: "Server started at http://localhost:8080"
#   GET  /api/questions     → returns JSON array of 3 questions
#   GET  /api/questions/2   → returns question 2 with description
#   POST /api/submit        → body: {"questionId":2,"code":"..."}
#                             correct code → {"verdict":"Accepted"}
#                             wrong code   → {"verdict":"Wrong Answer"}
#                             bad code     → {"verdict":"Compilation Error"}
#   MySQL: submissions table → new row added after each POST /api/submit

[Paste MASTER CONTEXT above this line]

TASK: Write SubmissionService + JudgeController + ApiServer + Main.java
This connects everything together into a working backend server.

## STEP A — service/SubmissionService.java

```java
package com.judge.service;

import com.judge.db.SubmissionDAO;
import com.judge.db.TestCaseDAO;
import com.judge.model.ExecutionResult;
import com.judge.model.Submission;
import com.judge.model.TestCase;
import java.util.List;

/**
 * SubmissionService is the brain of the judge.
 *
 * It does 4 things:
 *   1. Gets all test cases for a question from DB
 *   2. Runs the user's code against each test case using ExecutionEngine
 *   3. Compares actual output with expected output
 *   4. Decides the final verdict
 *
 * Think of it like an examiner who checks your answer sheet
 * against the answer key, one question at a time.
 */
public class SubmissionService {

    private ExecutionEngine engine;
    private TestCaseDAO testCaseDAO;
    private SubmissionDAO submissionDAO;

    // Constructor — sets up all the tools we need
    public SubmissionService() {
        this.engine = new ExecutionEngine();
        this.testCaseDAO = new TestCaseDAO();
        this.submissionDAO = new SubmissionDAO();
    }

    /**
     * Judge the user's code submission.
     * Runs code against all test cases and returns a Submission with verdict.
     *
     * @param questionId  Which question is being solved
     * @param code        The Java code submitted by user
     * @return Submission object with verdict filled in
     */
    public Submission judge(int questionId, String code) {

        // Step 1: Create a Submission object to store the result
        Submission submission = new Submission(questionId, code);

        // Step 2: Get all test cases for this question from MySQL
        List<TestCase> testCases = testCaseDAO.getTestCases(questionId);

        // If no test cases found in DB, we can't judge
        if (testCases.isEmpty()) {
            submission.setVerdict("No Test Cases Found");
            submission.setErrorMessage("This question has no test cases in the database.");
            submissionDAO.saveSubmission(submission);
            return submission;
        }

        // Step 3: Run the code against EACH test case one by one
        int passed = 0;               // count how many test cases passed
        int total = testCases.size(); // total number of test cases
        String failDetails = "";      // details about first failure

        for (int i = 0; i < total; i++) {
            TestCase tc = testCases.get(i);

            // Run the user's code with this test case's input
            ExecutionResult result = engine.execute(code, tc.getInput());

            // ── Check if there was a compilation error ──
            if (result.getError().contains("error:") || result.getError().contains("Temp.java")) {
                // Compilation failed — no need to check more test cases
                submission.setVerdict("Compilation Error");
                submission.setErrorMessage(result.getError());
                submission.setTimeTakenMs(result.getTimeTakenMs());
                submissionDAO.saveSubmission(submission);
                return submission;
            }

            // ── Check if there was a runtime error or TLE ──
            if (result.getError().startsWith("Time Limit Exceeded")) {
                submission.setVerdict("Time Limit Exceeded");
                submission.setErrorMessage("Your code ran for more than 2 seconds. Check for infinite loops.");
                submission.setTimeTakenMs(result.getTimeTakenMs());
                submissionDAO.saveSubmission(submission);
                return submission;
            }

            if (result.getError().startsWith("Runtime Error")) {
                submission.setVerdict("Runtime Error");
                submission.setErrorMessage(result.getError());
                submission.setTimeTakenMs(result.getTimeTakenMs());
                submissionDAO.saveSubmission(submission);
                return submission;
            }

            // ── Compare actual output with expected output ──
            // trim() removes extra spaces and newlines from both sides before comparing
            String actualOutput   = result.getOutput().trim();
            String expectedOutput = tc.getExpectedOutput().trim();

            if (actualOutput.equals(expectedOutput)) {
                // This test case passed!
                passed++;
            } else {
                // This test case failed — save details of first failure
                if (failDetails.isEmpty()) {
                    failDetails = "Test Case " + (i + 1) + " failed.\n" +
                                  "Expected: " + expectedOutput + "\n" +
                                  "Got:      " + actualOutput;
                }
            }

            // Update total time taken
            submission.setTimeTakenMs(result.getTimeTakenMs());
        }

        // Step 4: Decide final verdict based on how many test cases passed
        if (passed == total) {
            // All test cases passed → Accepted!
            submission.setVerdict("Accepted");
            submission.setOutput("✅ All " + total + "/" + total + " test cases passed!");
        } else {
            // Some test cases failed → Wrong Answer
            submission.setVerdict("Wrong Answer");
            submission.setOutput(passed + "/" + total + " test cases passed.");
            submission.setErrorMessage(failDetails);
        }

        // Step 5: Save this submission result to MySQL
        submissionDAO.saveSubmission(submission);

        return submission;
    }
}
```

## STEP B — controller/JudgeController.java

```java
package com.judge.controller;

import com.judge.db.QuestionDAO;
import com.judge.model.Submission;
import com.judge.service.SubmissionService;
import java.util.List;
import java.util.Map;

/**
 * JudgeController handles incoming requests from the frontend.
 * It calls the right service/DAO and formats the response as JSON.
 *
 * It has 3 jobs:
 *   1. Give back all questions (for dropdown menu)
 *   2. Give back one question by ID (for showing problem)
 *   3. Accept a code submission and return the verdict
 */
public class JudgeController {

    private QuestionDAO questionDAO;
    private SubmissionService submissionService;

    public JudgeController() {
        this.questionDAO = new QuestionDAO();
        this.submissionService = new SubmissionService();
    }

    /**
     * Get all questions as a JSON string.
     * Called when frontend needs to fill the dropdown menu.
     */
    public String getAllQuestions() {
        List<Map<String, String>> questions = questionDAO.getAllQuestions();

        // Build JSON array manually (no external library needed)
        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < questions.size(); i++) {
            Map<String, String> q = questions.get(i);
            json.append("{")
                .append("\"id\":").append(q.get("id")).append(",")
                .append("\"title\":\"").append(escapeJson(q.get("title"))).append("\",")
                .append("\"difficulty\":\"").append(q.get("difficulty")).append("\"")
                .append("}");

            if (i < questions.size() - 1) {
                json.append(","); // comma between items, not after last
            }
        }

        json.append("]");
        return json.toString();
    }

    /**
     * Get one question by ID as a JSON string.
     * Called when user selects a question from dropdown.
     */
    public String getQuestionById(int questionId) {
        Map<String, String> q = questionDAO.getQuestionById(questionId);

        if (q == null) {
            return "{\"success\":false,\"message\":\"Question not found\"}";
        }

        return "{" +
            "\"success\":true," +
            "\"data\":{" +
                "\"id\":" + q.get("id") + "," +
                "\"title\":\"" + escapeJson(q.get("title")) + "\"," +
                "\"description\":\"" + escapeJson(q.get("description")) + "\"," +
                "\"difficulty\":\"" + q.get("difficulty") + "\"" +
            "}" +
        "}";
    }

    /**
     * Judge a code submission and return verdict as JSON.
     * Called when user clicks Submit button.
     *
     * @param questionId  Which question
     * @param code        User's Java code
     * @return JSON string with verdict and details
     */
    public String submitCode(int questionId, String code) {
        // Run the judge
        Submission submission = submissionService.judge(questionId, code);

        String verdict = submission.getVerdict();
        String output  = submission.getOutput()       != null ? submission.getOutput()       : "";
        String error   = submission.getErrorMessage() != null ? submission.getErrorMessage() : "";

        // Build response JSON
        return "{" +
            "\"success\":true," +
            "\"data\":{" +
                "\"verdict\":\"" + verdict + "\"," +
                "\"output\":\"" + escapeJson(output) + "\"," +
                "\"error\":\"" + escapeJson(error) + "\"," +
                "\"timeTakenMs\":" + submission.getTimeTakenMs() +
            "}" +
        "}";
    }

    /**
     * Helper: escape special characters in JSON strings.
     * Prevents broken JSON if output contains quotes or newlines.
     */
    private String escapeJson(String text) {
        if (text == null) return "";
        return text
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }
}
```

## STEP C — controller/ApiServer.java

```java
package com.judge.controller;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * ApiServer starts an HTTP server on port 8080.
 * It listens for requests from the frontend and routes them.
 *
 * Routes:
 *   GET  /api/questions          → returns all questions as JSON
 *   GET  /api/questions/{id}     → returns one question
 *   POST /api/submit             → body: {"questionId":2,"code":"..."}
 *                                  returns verdict
 */
public class ApiServer {

    private static JudgeController controller = new JudgeController();

    /**
     * Start the HTTP server. Call this from Main.java.
     */
    public static void startServer() throws Exception {

        // Create server on port 8080, backlog 0 means use default queue
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Register URL paths to handler methods
        server.createContext("/api/questions", new QuestionsHandler());
        server.createContext("/api/submit",    new SubmitHandler());

        // Use default executor (handles one request at a time — fine for demo)
        server.setExecutor(null);
        server.start();

        System.out.println("========================================");
        System.out.println("✅ Server started at http://localhost:8080");
        System.out.println("Open index.html in your browser to use the judge.");
        System.out.println("========================================");
    }

    /**
     * Handles GET /api/questions and GET /api/questions/{id}
     */
    static class QuestionsHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {

            // Add CORS headers — needed so browser can call this from index.html
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Content-Type", "application/json");

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                // Browser sends OPTIONS preflight — just reply OK
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(200, -1);
                return;
            }

            if (!"GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"success\":false,\"message\":\"Method not allowed\"}");
                return;
            }

            // Figure out if URL is /api/questions or /api/questions/2
            String path = exchange.getRequestURI().getPath();
            // path will be like "/api/questions" or "/api/questions/2"

            String[] parts = path.split("/");
            // parts = ["", "api", "questions"] or ["", "api", "questions", "2"]

            if (parts.length == 3) {
                // /api/questions — return all questions
                String json = controller.getAllQuestions();
                sendResponse(exchange, 200, json);

            } else if (parts.length == 4) {
                // /api/questions/2 — return question with id=2
                try {
                    int questionId = Integer.parseInt(parts[3]);
                    String json = controller.getQuestionById(questionId);
                    sendResponse(exchange, 200, json);
                } catch (NumberFormatException e) {
                    sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid question ID\"}");
                }

            } else {
                sendResponse(exchange, 404, "{\"success\":false,\"message\":\"Not found\"}");
            }
        }
    }

    /**
     * Handles POST /api/submit
     * Reads JSON body: {"questionId": 2, "code": "public class Temp {...}"}
     * Returns: {"success":true,"data":{"verdict":"Accepted",...}}
     */
    static class SubmitHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {

            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Content-Type", "application/json");

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(200, -1);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"success\":false,\"message\":\"Use POST method\"}");
                return;
            }

            // Read the request body
            InputStream is = exchange.getRequestBody();
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            is.close();

            // Parse questionId and code from the JSON body manually
            // Body looks like: {"questionId":2,"code":"public class Temp {...}"}
            try {
                int questionId = parseIntFromJson(body, "questionId");
                String code    = parseStringFromJson(body, "code");

                if (code == null || code.trim().isEmpty()) {
                    sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Code is empty\"}");
                    return;
                }

                System.out.println("Received submission for question " + questionId);

                // Call the controller to judge the code
                String result = controller.submitCode(questionId, code);
                sendResponse(exchange, 200, result);

            } catch (Exception e) {
                System.out.println("Error parsing request: " + e.getMessage());
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Bad request format\"}");
            }
        }
    }

    /**
     * Helper: send JSON response back to the browser.
     */
    static void sendResponse(HttpExchange exchange, int statusCode, String jsonBody) throws IOException {
        byte[] bytes = jsonBody.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    /**
     * Helper: extract an integer value from a JSON string.
     * Example: parseIntFromJson("{\"questionId\":2}", "questionId") → 2
     */
    static int parseIntFromJson(String json, String key) {
        String search = "\"" + key + "\":";
        int start = json.indexOf(search) + search.length();
        int end = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)))) {
            end++;
        }
        return Integer.parseInt(json.substring(start, end).trim());
    }

    /**
     * Helper: extract a string value from a JSON string.
     * Example: parseStringFromJson("{\"code\":\"hello\"}", "code") → "hello"
     * Handles escaped characters inside the string.
     */
    static String parseStringFromJson(String json, String key) {
        String search = "\"" + key + "\":\"";
        int start = json.indexOf(search);
        if (start == -1) return null;
        start += search.length();

        StringBuilder result = new StringBuilder();
        int i = start;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                // Handle escape sequences like \n, \", \\
                char next = json.charAt(i + 1);
                if (next == 'n')       result.append('\n');
                else if (next == '"')  result.append('"');
                else if (next == '\\') result.append('\\');
                else if (next == 't')  result.append('\t');
                else                   result.append(next);
                i += 2;
            } else if (c == '"') {
                break; // end of the string value
            } else {
                result.append(c);
                i++;
            }
        }
        return result.toString();
    }
}
```

## STEP D — main/Main.java

```java
package com.judge.main;

import com.judge.controller.ApiServer;

/**
 * Main.java — entry point of the program.
 * Run this to start the server.
 */
public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("Starting Online Code Judge...");
        ApiServer.startServer();
    }
}
```

## STEP E — How to Compile + Run Everything

```bash
# Go into JAVAAAA folder first
cd JAVAAAA

# ── Compile all Java files (Windows ← use semicolons) ──
javac -cp "lib/mysql-connector-j-8.x.x.jar;src" -d out src/com/judge/model/*.java
javac -cp "lib/mysql-connector-j-8.x.x.jar;src" -d out src/com/judge/db/*.java
javac -cp "lib/mysql-connector-j-8.x.x.jar;src;out" -d out src/com/judge/service/*.java
javac -cp "lib/mysql-connector-j-8.x.x.jar;src;out" -d out src/com/judge/controller/*.java
javac -cp "lib/mysql-connector-j-8.x.x.jar;src;out" -d out src/com/judge/main/Main.java

# ── Compile all Java files (Mac/Linux ← use colons) ──
javac -cp "lib/mysql-connector-j-8.x.x.jar:src" -d out src/com/judge/model/*.java
javac -cp "lib/mysql-connector-j-8.x.x.jar:src" -d out src/com/judge/db/*.java
javac -cp "lib/mysql-connector-j-8.x.x.jar:src:out" -d out src/com/judge/service/*.java
javac -cp "lib/mysql-connector-j-8.x.x.jar:src:out" -d out src/com/judge/controller/*.java
javac -cp "lib/mysql-connector-j-8.x.x.jar:src:out" -d out src/com/judge/main/Main.java

# ── Run the server (Windows) ──
java -cp "lib/mysql-connector-j-8.x.x.jar;out" com.judge.main.Main

# ── Run the server (Mac/Linux) ──
java -cp "lib/mysql-connector-j-8.x.x.jar:out" com.judge.main.Main
```

Expected terminal output:
```
Starting Online Code Judge...
========================================
✅ Server started at http://localhost:8080
Open index.html in your browser to use the judge.
========================================
```

## STEP F — API Test in Browser / Postman

Test these 3 URLs to confirm everything works:

```
GET  http://localhost:8080/api/questions
     → Should return: [{"id":1,"title":"Hello World","difficulty":"Easy"}, ...]

GET  http://localhost:8080/api/questions/2
     → Should return: {"success":true,"data":{"id":2,"title":"Sum of Two Numbers",...}}

POST http://localhost:8080/api/submit
     Body (raw JSON):
     {
       "questionId": 1,
       "code": "public class Temp { public static void main(String[] args) { System.out.println(\"Hello, World!\"); } }"
     }
     → Should return: {"success":true,"data":{"verdict":"Accepted",...}}
```

## CHECKLIST — Before moving to Prompt 5:
- [ ] All files compile without errors
- [ ] Server starts → "✅ Server started at http://localhost:8080"
- [ ] GET /api/questions → 3 questions returned as JSON
- [ ] POST /api/submit with Hello World code → verdict: "Accepted"
- [ ] POST /api/submit with wrong code → verdict: "Wrong Answer"
- [ ] POST /api/submit with syntax error → verdict: "Compilation Error"
- [ ] MySQL: submissions table → new rows appearing after each POST

---

# ══════════════════════════════════════════════════════════
# PROMPT 5 — Frontend Improvement (index.html + style.css + script.js)
# ══════════════════════════════════════════════════════════
# After this prompt verify:
#   Open index.html in browser (server must be running)
#   Dropdown loads all 3 questions from DB
#   Select question → description shows below
#   Paste correct code → Submit → green "✅ Accepted" box appears
#   Paste wrong code  → Submit → red  "❌ Wrong Answer" box appears
#   Blank textarea    → Submit → shows "Please write some code first"

[Paste MASTER CONTEXT above this line]

TASK: Rewrite index.html + style.css + script.js completely.
Keep same 2-panel layout (left: problem, right: code editor + output).
Make the verdict display clear and colorful for teacher demo.

## STEP A — index.html (complete rewrite)

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Online Code Judge</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>

<!-- Top navbar -->
<nav class="navbar">
    <span class="brand">⚖️ Online Code Judge</span>
    <span class="subtitle">Phase 2 Demo — Code Titans</span>
</nav>

<div class="main-container">

    <!-- LEFT PANEL: Problem Statement -->
    <div class="left-panel">

        <!-- Question selector dropdown -->
        <div class="question-selector">
            <label for="questionSelect">Select Question:</label>
            <select id="questionSelect" onchange="loadQuestion()">
                <option value="">-- Choose a Question --</option>
                <!-- Options are filled by JavaScript from /api/questions -->
            </select>
        </div>

        <!-- Difficulty badge + title (shown after selecting) -->
        <div id="problemHeader" class="problem-header hidden">
            <span id="difficultyBadge" class="badge"></span>
            <h2 id="problemTitle"></h2>
        </div>

        <!-- Problem description text -->
        <div id="problemDescription" class="problem-description">
            <p class="placeholder-text">👆 Select a question above to see the problem statement.</p>
        </div>

    </div>

    <!-- RIGHT PANEL: Code Editor + Submit + Output -->
    <div class="right-panel">

        <!-- Code textarea -->
        <div class="editor-header">
            <span>Java Code Editor</span>
            <button class="clear-btn" onclick="clearCode()">Clear</button>
        </div>
        <textarea
            id="codeArea"
            class="code-editor"
            placeholder="// Write your Java solution here&#10;// Your class MUST be named: Temp&#10;&#10;public class Temp {&#10;    public static void main(String[] args) {&#10;        // your code here&#10;    }&#10;}"
            spellcheck="false">
        </textarea>

        <!-- Submit button -->
        <div class="button-row">
            <button id="submitBtn" class="submit-btn" onclick="submitCode()">
                ▶ Submit
            </button>
            <span id="loadingText" class="loading-text hidden">⏳ Judging your code...</span>
        </div>

        <!-- Output / Result box -->
        <div id="outputBox" class="output-box hidden">
            <div id="verdictLine" class="verdict-line"></div>
            <pre id="outputDetails" class="output-details"></pre>
        </div>

    </div>
</div>

<script src="script.js"></script>
</body>
</html>
```

## STEP B — style.css (complete rewrite)

```css
/* ── Reset ── */
* { margin: 0; padding: 0; box-sizing: border-box; }

body {
    font-family: 'Segoe UI', Arial, sans-serif;
    background: #0d1117;
    color: #e6edf3;
    height: 100vh;
    display: flex;
    flex-direction: column;
    overflow: hidden;
}

/* ── Navbar ── */
.navbar {
    background: #161b22;
    border-bottom: 1px solid #30363d;
    padding: 12px 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    flex-shrink: 0;
}
.brand   { font-size: 18px; font-weight: 600; color: #58a6ff; }
.subtitle{ font-size: 13px; color: #8b949e; }

/* ── Main two-panel layout ── */
.main-container {
    display: flex;
    flex: 1;
    overflow: hidden;
}

/* ── Left panel ── */
.left-panel {
    width: 42%;
    background: #161b22;
    border-right: 1px solid #30363d;
    padding: 16px;
    overflow-y: auto;
    display: flex;
    flex-direction: column;
    gap: 14px;
}

/* Question dropdown */
.question-selector label {
    display: block;
    font-size: 12px;
    color: #8b949e;
    margin-bottom: 6px;
}
#questionSelect {
    width: 100%;
    padding: 8px 10px;
    background: #0d1117;
    border: 1px solid #30363d;
    border-radius: 6px;
    color: #e6edf3;
    font-size: 14px;
    cursor: pointer;
}
#questionSelect:focus { outline: none; border-color: #58a6ff; }

/* Difficulty badge */
.problem-header { display: flex; align-items: center; gap: 10px; }
.badge {
    padding: 3px 10px;
    border-radius: 12px;
    font-size: 12px;
    font-weight: 600;
}
.badge-easy   { background: #1a4731; color: #3fb950; }
.badge-medium { background: #3d2e00; color: #d29922; }
.badge-hard   { background: #3d0000; color: #f85149; }

/* Problem title */
#problemTitle { font-size: 18px; font-weight: 600; color: #e6edf3; }

/* Problem description */
.problem-description {
    background: #0d1117;
    border: 1px solid #30363d;
    border-radius: 8px;
    padding: 14px;
    font-size: 14px;
    line-height: 1.7;
    white-space: pre-wrap;
    color: #c9d1d9;
    flex: 1;
}
.placeholder-text { color: #484f58; font-style: italic; }

/* Hidden class */
.hidden { display: none !important; }

/* ── Right panel ── */
.right-panel {
    flex: 1;
    display: flex;
    flex-direction: column;
    background: #0d1117;
    padding: 12px;
    gap: 10px;
    overflow: hidden;
}

/* Editor header row */
.editor-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 12px;
    color: #8b949e;
}
.clear-btn {
    background: transparent;
    border: 1px solid #30363d;
    border-radius: 6px;
    color: #8b949e;
    padding: 4px 10px;
    font-size: 12px;
    cursor: pointer;
}
.clear-btn:hover { border-color: #8b949e; color: #e6edf3; }

/* Code textarea */
.code-editor {
    flex: 1;
    width: 100%;
    background: #161b22;
    border: 1px solid #30363d;
    border-radius: 8px;
    color: #e6edf3;
    font-family: 'Courier New', monospace;
    font-size: 14px;
    padding: 12px;
    resize: none;
    outline: none;
    line-height: 1.6;
}
.code-editor:focus { border-color: #58a6ff; }

/* Submit button row */
.button-row {
    display: flex;
    align-items: center;
    gap: 14px;
    flex-shrink: 0;
}
.submit-btn {
    background: #238636;
    border: 1px solid #2ea043;
    border-radius: 6px;
    color: #ffffff;
    font-size: 15px;
    font-weight: 600;
    padding: 10px 28px;
    cursor: pointer;
    transition: background 0.15s;
}
.submit-btn:hover    { background: #2ea043; }
.submit-btn:disabled { background: #3d4450; border-color: #484f58; cursor: not-allowed; }

.loading-text { font-size: 13px; color: #d29922; }

/* Output box */
.output-box {
    background: #161b22;
    border: 1px solid #30363d;
    border-radius: 8px;
    padding: 14px;
    flex-shrink: 0;
    max-height: 180px;
    overflow-y: auto;
}

/* Verdict line */
.verdict-line {
    font-size: 16px;
    font-weight: 700;
    margin-bottom: 8px;
}
.verdict-accepted         { color: #3fb950; }
.verdict-wrong-answer     { color: #f85149; }
.verdict-compilation-error{ color: #ff7b72; }
.verdict-runtime-error    { color: #ffa657; }
.verdict-tle              { color: #d29922; }

/* Output details text */
.output-details {
    font-family: 'Courier New', monospace;
    font-size: 13px;
    color: #8b949e;
    white-space: pre-wrap;
    line-height: 1.5;
}
```

## STEP C — script.js (complete rewrite)

```javascript
// Base URL of the Java backend server
var BASE_URL = "http://localhost:8080";

// ─────────────────────────────────────────
// Called when page loads — fetch all questions
// ─────────────────────────────────────────
window.onload = function() {
    loadAllQuestions();
};

// Fetch question list from backend and fill the dropdown
function loadAllQuestions() {
    fetch(BASE_URL + "/api/questions")
        .then(function(response) {
            return response.json();
        })
        .then(function(questions) {
            var select = document.getElementById("questionSelect");

            // Add one <option> for each question
            for (var i = 0; i < questions.length; i++) {
                var q = questions[i];
                var option = document.createElement("option");
                option.value = q.id;
                option.text  = q.id + ". " + q.title + " (" + q.difficulty + ")";
                select.appendChild(option);
            }
        })
        .catch(function(err) {
            console.log("Could not load questions. Is server running?", err);
        });
}

// ─────────────────────────────────────────
// Called when user picks a question from dropdown
// ─────────────────────────────────────────
function loadQuestion() {
    var questionId = document.getElementById("questionSelect").value;

    if (!questionId) return; // nothing selected

    // Fetch the full question details
    fetch(BASE_URL + "/api/questions/" + questionId)
        .then(function(response) {
            return response.json();
        })
        .then(function(res) {
            if (!res.success) {
                alert("Failed to load question.");
                return;
            }

            var q = res.data;

            // Show the difficulty badge
            var badge = document.getElementById("difficultyBadge");
            badge.textContent = q.difficulty;
            badge.className = "badge badge-" + q.difficulty.toLowerCase();

            // Show title and description
            document.getElementById("problemTitle").textContent = q.title;
            document.getElementById("problemDescription").textContent = q.description;

            // Show the header row
            document.getElementById("problemHeader").classList.remove("hidden");

            // Clear old output when new question loads
            document.getElementById("outputBox").classList.add("hidden");
        })
        .catch(function(err) {
            console.log("Error loading question:", err);
        });
}

// ─────────────────────────────────────────
// Called when user clicks Submit button
// ─────────────────────────────────────────
function submitCode() {
    var questionId = document.getElementById("questionSelect").value;
    var code       = document.getElementById("codeArea").value.trim();

    // Basic validation
    if (!questionId) {
        showError("Please select a question first.");
        return;
    }
    if (!code) {
        showError("Please write some code first.");
        return;
    }

    // Disable button and show loading message
    var btn = document.getElementById("submitBtn");
    btn.disabled = true;
    document.getElementById("loadingText").classList.remove("hidden");
    document.getElementById("outputBox").classList.add("hidden");

    // Send code to backend
    fetch(BASE_URL + "/api/submit", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            questionId: parseInt(questionId),
            code: code
        })
    })
    .then(function(response) {
        return response.json();
    })
    .then(function(res) {
        // Hide loading, enable button
        btn.disabled = false;
        document.getElementById("loadingText").classList.add("hidden");

        if (!res.success) {
            showError("Server error: " + res.message);
            return;
        }

        displayVerdict(res.data);
    })
    .catch(function(err) {
        btn.disabled = false;
        document.getElementById("loadingText").classList.add("hidden");
        showError("Cannot reach server. Is it running on port 8080?");
    });
}

// ─────────────────────────────────────────
// Show the verdict result in the output box
// ─────────────────────────────────────────
function displayVerdict(data) {
    var verdict = data.verdict;
    var output  = data.output  || "";
    var error   = data.error   || "";
    var time    = data.timeTakenMs || 0;

    var verdictLine = document.getElementById("verdictLine");
    var outputDetails = document.getElementById("outputDetails");

    // Set verdict text and color class
    if (verdict === "Accepted") {
        verdictLine.textContent = "✅ Accepted";
        verdictLine.className = "verdict-line verdict-accepted";
        outputDetails.textContent = output + "\n⏱ Time: " + time + "ms";

    } else if (verdict === "Wrong Answer") {
        verdictLine.textContent = "❌ Wrong Answer";
        verdictLine.className = "verdict-line verdict-wrong-answer";
        outputDetails.textContent = output + "\n\n" + error;

    } else if (verdict === "Compilation Error") {
        verdictLine.textContent = "🔴 Compilation Error";
        verdictLine.className = "verdict-line verdict-compilation-error";
        outputDetails.textContent = error;

    } else if (verdict === "Runtime Error") {
        verdictLine.textContent = "💥 Runtime Error";
        verdictLine.className = "verdict-line verdict-runtime-error";
        outputDetails.textContent = error;

    } else if (verdict === "Time Limit Exceeded") {
        verdictLine.textContent = "⏱️ Time Limit Exceeded";
        verdictLine.className = "verdict-line verdict-tle";
        outputDetails.textContent = "Your code ran for more than 2 seconds.\nCheck for infinite loops.";

    } else {
        verdictLine.textContent = "⚠️ " + verdict;
        verdictLine.className = "verdict-line verdict-wrong-answer";
        outputDetails.textContent = error || output;
    }

    // Show the output box
    document.getElementById("outputBox").classList.remove("hidden");
}

// ─────────────────────────────────────────
// Show a simple error message in the output box
// ─────────────────────────────────────────
function showError(msg) {
    var verdictLine = document.getElementById("verdictLine");
    verdictLine.textContent = "⚠️ Error";
    verdictLine.className = "verdict-line verdict-wrong-answer";
    document.getElementById("outputDetails").textContent = msg;
    document.getElementById("outputBox").classList.remove("hidden");
}

// Clear the code textarea
function clearCode() {
    document.getElementById("codeArea").value = "";
    document.getElementById("outputBox").classList.add("hidden");
}
```

## STEP D — End-to-End Demo Test

With server running, open index.html in Chrome. Test these 4 scenarios for teacher:

**Scenario 1: Correct Answer**
Select "Sum of Two Numbers", paste this code, click Submit:
```java
import java.util.Scanner;
public class Temp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int a = sc.nextInt();
        int b = sc.nextInt();
        System.out.println(a + b);
    }
}
```
Expected: Green "✅ Accepted — 3/3 test cases passed!"

**Scenario 2: Wrong Answer**
Select "Even or Odd", paste this WRONG code:
```java
import java.util.Scanner;
public class Temp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        System.out.println("Wrong"); // intentionally wrong
    }
}
```
Expected: Red "❌ Wrong Answer — Test Case 1 failed"

**Scenario 3: Compilation Error**
Paste this broken code:
```java
public class Temp {
    public static void main(String[] args) {
        int x =   // missing value
    }
}
```
Expected: Orange "🔴 Compilation Error" with compiler message

**Scenario 4: Infinite Loop**
Paste this code:
```java
public class Temp {
    public static void main(String[] args) {
        while(true) { }
    }
}
```
Expected: Yellow "⏱️ Time Limit Exceeded"

## FINAL CHECKLIST — Project Complete ✅
- [ ] Server running → "✅ Server started at http://localhost:8080"
- [ ] index.html opens in browser, questions load in dropdown
- [ ] Scenario 1: Correct code → ✅ Accepted (green)
- [ ] Scenario 2: Wrong output → ❌ Wrong Answer (red) with expected vs got
- [ ] Scenario 3: Syntax error → 🔴 Compilation Error (orange)
- [ ] Scenario 4: Infinite loop → ⏱️ Time Limit Exceeded (yellow)
- [ ] MySQL: submissions table has rows for each Submit click
- [ ] Teacher can open MySQL Workbench and see all submissions stored
