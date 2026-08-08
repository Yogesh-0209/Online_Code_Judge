# Online Code Judge — GPT Pseudocode Prompts
# ══════════════════════════════════════════════════════════
# HOW TO USE:
#   1. Open ChatGPT (or any AI)
#   2. Copy one prompt at a time
#   3. GPT will give you pseudocode (plain English, no real code)
#   4. Use that pseudocode as your REFERENCE while writing Java
#      in Claude Code
#   5. Go folder by folder — model → db → service → controller → main
# ══════════════════════════════════════════════════════════

---

# ══════════════════════════════════════════════════════════
# GPT PROMPT 1 — model/ folder
# Files: TestCase.java, ExecutionResult.java, Submission.java
# ══════════════════════════════════════════════════════════

```
I am a second-year B.Tech student building an Online Code Judge in Java.
I need you to explain what 3 simple Java classes should do — in plain pseudocode,
no actual Java code, just easy English steps.

PROJECT CONTEXT:
- Users submit Java code to solve coding problems
- Backend compiles and runs the code
- Compares actual output with expected output from MySQL database
- Returns verdict: Accepted / Wrong Answer / Compilation Error / Runtime Error / TLE

──── FILE 1: TestCase.java (inside model/ folder) ────

This class STORES one test case from the database.
Each test case has:
- id: a number (the row id from MySQL)
- questionId: which question this test case belongs to
- input: the text we feed into the user's program as keyboard input
- expectedOutput: what the program SHOULD print
- isSample: true/false (is this a visible sample test case?)

Give me pseudocode for:
1. What fields (variables) does this class have?
2. What does the constructor do? (how do we create a TestCase object)
3. What getter methods does it need? (methods to read each field)

──── FILE 2: ExecutionResult.java (inside model/ folder) ────

This class STORES the result after running a user's code.
It has:
- output: what the program actually printed
- error: any error message (compiler error or runtime exception)
- timeTakenMs: how many milliseconds the program took to run

Give me pseudocode for:
1. What fields does this class have?
2. Constructor
3. A method called hasError() — returns true if there was any error
4. Getter methods for all fields

──── FILE 3: Submission.java (inside model/ folder) ────

This class represents ONE attempt by a user to solve a question.
It has:
- questionId: which question they tried
- code: the Java code they submitted
- verdict: the result (Accepted / Wrong Answer / etc.)
- output: what their code actually printed
- errorMessage: error details if any
- timeTakenMs: execution time

Give me pseudocode for:
1. Fields
2. Constructor (only takes questionId and code — verdict filled later)
3. Setter methods (to fill verdict/output/error after judging)
4. Getter methods

Keep it super simple — like you are explaining to someone who just learned
what a class and object is.
```

---

# ══════════════════════════════════════════════════════════
# GPT PROMPT 2 — db/ folder
# Files: DatabaseConnection.java, QuestionDAO.java,
#        TestCaseDAO.java, SubmissionDAO.java
# ══════════════════════════════════════════════════════════

```
I am a second-year B.Tech student building an Online Code Judge in Java.
I need pseudocode (plain English, NO actual Java code) for 4 database files.

PROJECT CONTEXT:
- Database: MySQL, database name = online_judge
- Tables: questions, test_cases, submissions
- We connect to MySQL using JDBC (mysql-connector JAR)
- DAO = Data Access Object = a helper class just for database queries

questions table columns:
  id, title, description, difficulty, created_at

test_cases table columns:
  id, question_id, input, expected_output, is_sample

submissions table columns:
  id, question_id, code, verdict, output, error_msg, time_taken, submitted_at

──── FILE 1: DatabaseConnection.java ────

This file gives us a connection to MySQL.
Think of it like: dialing a phone number to reach the database.

Give me pseudocode for:
1. What 3 pieces of information do we need to connect? (URL, username, password)
2. A method called getConnection() — what does it do step by step?
3. A main() method just for testing the connection

──── FILE 2: QuestionDAO.java ────

This file reads questions from the questions table.

Give me pseudocode for:
1. A method called getAllQuestions()
   - What SQL query does it use?
   - How does it loop through results?
   - What does it return? (List of Maps — each Map has id, title, description, difficulty)
   
2. A method called getQuestionById(questionId)
   - What SQL query does it use?
   - How does it find just one row?
   - What does it return?

3. What do we do in BOTH methods after the query runs?
   (IMPORTANT: what should we close/release?)

──── FILE 3: TestCaseDAO.java ────

This file reads test cases for a specific question.

Give me pseudocode for:
1. A method called getTestCases(questionId)
   - What SQL query does it use? (hint: WHERE question_id = ?)
   - How does it loop through each row?
   - It should return a List of TestCase objects
   - What fields does it read from each row?

──── FILE 4: SubmissionDAO.java ────

This file saves a submission result to the submissions table.

Give me pseudocode for:
1. A method called saveSubmission(submission)
   - What SQL INSERT query does it use?
   - What 6 values does it insert?
   - What happens after the INSERT runs?

Keep explanation beginner-level. Assume I know what a for loop and
if-else is, but I am new to SQL and JDBC.
```

---

# ══════════════════════════════════════════════════════════
# GPT PROMPT 3 — service/ folder
# Files: ExecutionEngine.java, SubmissionService.java
# ══════════════════════════════════════════════════════════

```
I am a second-year B.Tech student building an Online Code Judge in Java.
I need pseudocode (plain English, NO actual Java code) for 2 service files.

PROJECT CONTEXT:
- Users submit Java code
- We compile it using the terminal command "javac Temp.java"
- We run it using the terminal command "java Temp"
- We compare output with expected output from MySQL
- Verdicts: Accepted / Wrong Answer / Compilation Error / Runtime Error / TLE
- Time limit: 2 seconds maximum per execution

──── FILE 1: ExecutionEngine.java ────

This is the MOST IMPORTANT file. It actually runs user code.
Think of it like: a robot teacher who takes a student's paper,
runs it on a computer, and reports what happened.

Give me step-by-step pseudocode for ONE method called execute(code, input):

STEP 1 — Save the code
  - We have the code as a text string
  - We need to save it to a file called "Temp.java" on disk
  - What could go wrong here?

STEP 2 — Compile the code
  - We use ProcessBuilder to run the command: javac Temp.java
  - How do we wait for it to finish? (with a timeout of 2 seconds)
  - How do we check if compilation succeeded or failed?
  - Where does the error message go if compilation fails?
  - What do we return if compilation fails?

STEP 3 — Run the code
  - We use ProcessBuilder to run the command: java Temp
  - How do we feed the input string into the program?
    (hint: like typing into keyboard — writing to process input stream)
  - How do we wait with a 2-second timeout?
  - What do we return if it runs more than 2 seconds?
  - How do we read the output the program printed?
  - How do we check if it crashed (exit code check)?

STEP 4 — Cleanup
  - After EVERY execution (success or failure), what files should we delete?
  - Why is cleanup important?

STEP 5 — Return
  - Return an ExecutionResult with output, error, and time taken

──── FILE 2: SubmissionService.java ────

This file is the BRAIN — it connects everything together.
It takes user code, runs it against ALL test cases from DB, and decides verdict.

Give me step-by-step pseudocode for ONE method called judge(questionId, code):

STEP 1 — Get test cases
  - Call TestCaseDAO to get all test cases for this questionId
  - What if the list is empty? Return what verdict?

STEP 2 — Loop through test cases
  - For EACH test case in the list:
    a. Call ExecutionEngine.execute(code, testCase.input)
    b. Check for Compilation Error — how to detect?
       → If yes, return immediately with verdict "Compilation Error"
    c. Check for Time Limit Exceeded — how to detect?
       → If yes, return immediately with verdict "Time Limit Exceeded"  
    d. Check for Runtime Error — how to detect?
       → If yes, return immediately with verdict "Runtime Error"
    e. Compare actual output with expected output (trim whitespace first!)
       → If match: increment passed counter
       → If no match: save details of this failure (which test case, expected vs got)

STEP 3 — Decide final verdict
  - If passed == total test cases → verdict = "Accepted"
  - Else → verdict = "Wrong Answer" (include failure details)

STEP 4 — Save to DB
  - Call SubmissionDAO.saveSubmission() with the final Submission object

STEP 5 — Return the Submission object

Use very simple language. Give numbered steps. No code.
```

---

# ══════════════════════════════════════════════════════════
# GPT PROMPT 4 — controller/ folder
# Files: JudgeController.java, ApiServer.java
# ══════════════════════════════════════════════════════════

```
I am a second-year B.Tech student building an Online Code Judge in Java.
I need pseudocode (plain English, NO actual Java code) for 2 controller files.

PROJECT CONTEXT:
- We have a Java HTTP server running on port 8080
- Frontend (HTML page) sends requests to this server
- Server is built using com.sun.net.httpserver.HttpServer (built into Java JDK)
- No Spring, no frameworks — just plain Java

API ENDPOINTS we need:
  GET  /api/questions        → return all questions as JSON
  GET  /api/questions/{id}   → return one question as JSON
  POST /api/submit           → body has {questionId, code}, return verdict as JSON

JSON response format:
  Success: { "success": true,  "data": { ... } }
  Error:   { "success": false, "message": "..." }

──── FILE 1: JudgeController.java ────

This file handles the LOGIC for each API call.
It calls QuestionDAO and SubmissionService, then builds JSON responses.

Give me pseudocode for these 3 methods:

1. getAllQuestions()
   - Call QuestionDAO.getAllQuestions()
   - Build a JSON array string manually (without any library)
   - Each question: {"id":1, "title":"Two Sum", "difficulty":"Easy"}
   - Return the JSON string

2. getQuestionById(questionId)
   - Call QuestionDAO.getQuestionById(questionId)
   - If not found → return error JSON
   - If found → return success JSON with all fields

3. submitCode(questionId, code)
   - Call SubmissionService.judge(questionId, code)
   - Get verdict, output, error, timeTaken from result
   - Build and return JSON string with all these fields

4. escapeJson(text) helper method
   - Why do we need this? (what characters break JSON?)
   - What characters should we replace and with what?

──── FILE 2: ApiServer.java ────

This file starts the HTTP server and routes requests to handlers.
Think of it like a receptionist: someone calls (request comes in),
receptionist routes them to the right person (handler).

Give me pseudocode for:

1. startServer() method
   - How do we create an HttpServer on port 8080?
   - How do we register which URL goes to which handler?
   - How do we start it?

2. QuestionsHandler — handles GET /api/questions and GET /api/questions/1
   - How do we check if the request is GET?
   - How do we read the URL path? (e.g., /api/questions/2)
   - How do we split the path to get the ID? (like splitting "a/b/c" by "/")
   - How do we decide if it's "get all" vs "get one"?
   - How do we send JSON response back?

3. SubmitHandler — handles POST /api/submit
   - How do we read the request body? (the JSON the frontend sends)
   - How do we extract questionId from the JSON string? (manual parsing)
   - How do we extract code string from the JSON? (careful with escapes!)
   - How do we call JudgeController and send back the result?

4. CORS headers — why do we need them?
   - What is CORS in simple terms?
   - Which headers should we add to every response?

5. What is the OPTIONS request and why do we need to handle it?

Keep everything super simple and step by step. No actual Java.
```

---

# ══════════════════════════════════════════════════════════
# GPT PROMPT 5 — main/ folder
# File: Main.java
# ══════════════════════════════════════════════════════════

```
I am a second-year B.Tech student building an Online Code Judge in Java.
I need pseudocode for the entry point file: Main.java

PROJECT CONTEXT:
- This is the file we RUN to start everything
- It just needs to call ApiServer.startServer()
- The server then listens for requests on port 8080

Give me pseudocode for Main.java:

1. What is the main() method? Why is it the entry point?
2. What is the one thing main() needs to do here?
3. Why does it need "throws Exception"?

Also give me the compile and run commands I should use:

QUESTION 1: How do I compile ALL Java files at once?
- I have a lib/ folder with mysql-connector JAR
- I have a src/ folder with all .java files in packages
- I want compiled .class files to go into an out/ folder
- Give me the javac command for BOTH Windows and Mac/Linux

QUESTION 2: How do I run the server after compiling?
- Give me the java command for BOTH Windows and Mac/Linux

QUESTION 3: After server starts, how do I verify it works?
- Which URL should I open in browser to test?
- What should I see if it is working?

Keep it very simple and beginner friendly.
```

---

# ══════════════════════════════════════════════════════════
# GPT PROMPT 6 — BONUS: Adding New Questions to DB
# (Dynamic — any new question added to DB appears on frontend)
# ══════════════════════════════════════════════════════════

```
I am building an Online Code Judge where:
- Questions are stored in a MySQL database
- Frontend fetches them via GET /api/questions
- Test cases are also in MySQL (test_cases table)

I want to understand: how do I add a NEW question so it
automatically shows up on the frontend without changing any code?

Give me step-by-step pseudocode / explanation for:

1. What SQL INSERT do I run to add a new question?
   (what values go in the questions table?)

2. What SQL INSERT do I run to add test cases for that question?
   (what values go in the test_cases table?)

3. After I run these INSERTs in MySQL Workbench:
   - Do I need to restart the Java server? Why or why not?
   - How does the frontend pick up the new question?
   - What will the user see in the dropdown?

4. What is the INPUT FORMAT I should define for each new question?
   - Why is input format important for the judge?
   - What happens if the user's code reads input differently than expected?

Give me one example: adding "Reverse a String" as a new question with
3 test cases. Show the exact logic (not Java code, just steps and example data).
```
