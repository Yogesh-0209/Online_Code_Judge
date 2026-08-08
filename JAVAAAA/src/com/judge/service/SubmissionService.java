package com.judge.service;

import com.judge.dao.SubmissionDAO;
import com.judge.dao.TestCaseDAO;
import com.judge.engine.ExecutionEngine;
import com.judge.model.ExecutionResult;
import com.judge.model.Submission;
import com.judge.model.TestCase;
import com.judge.service.LeaderboardService;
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
    private LeaderboardService leaderboardService;

    // Constructor — sets up all the tools we need
    public SubmissionService() {
        this.engine = new ExecutionEngine();
        this.testCaseDAO = new TestCaseDAO();
        this.submissionDAO = new SubmissionDAO();
        this.leaderboardService = new LeaderboardService();
    }

    /**
     * Judge the user's code submission.
     * Runs code against all test cases and returns a Submission with verdict.
     *
     * @param userId      Which user is submitting
     * @param code        The Java code submitted by user
     * @return Submission object with verdict filled in
     */
    public Submission judge(int userId, int questionId, String code) {

        // Step 1: Create a Submission object to store the result
        Submission submission = new Submission(userId, questionId, code);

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

            // ── Check if there was a TLE ──
            if (result.getError().startsWith("Time Limit Exceeded")) {
                submission.setVerdict("Time Limit Exceeded");
                submission.setErrorMessage("Your code ran for more than 2 seconds. Check for infinite loops.");
                submission.setTimeTakenMs(result.getTimeTakenMs());
                submissionDAO.saveSubmission(submission);
                return submission;
            }

            // ── Check if there was a runtime error ──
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
            submission.setOutput("All " + total + "/" + total + " test cases passed!");
        } else {
            // Some test cases failed → Wrong Answer
            submission.setVerdict("Wrong Answer");
            submission.setOutput(passed + "/" + total + " test cases passed.");
            submission.setErrorMessage(failDetails);
        }

        // Step 5: Save this submission result to MySQL
        submissionDAO.saveSubmission(submission);

        // Step 6: Update leaderboard with submission result
        leaderboardService.updateUserStats(userId, submission.getVerdict());

        return submission;
    }
}
