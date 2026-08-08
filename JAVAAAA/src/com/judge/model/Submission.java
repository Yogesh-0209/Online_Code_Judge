package com.judge.model;

import java.sql.Timestamp;

/**
 * Submission represents one attempt by the user to solve a question.
 * It holds the code they wrote, and the result after we judge it.
 */
public class Submission {

    private int id;
    private int userId;            // which user submitted
    private int questionId;        // which question they tried
    private String code;           // the Java code they submitted
    private String verdict;        // result: Accepted / Wrong Answer / etc.
    private String output;         // actual output from their code
    private String errorMessage;   // error if any
    private long timeTakenMs;      // how long it took
    private Timestamp submittedAt; // when it was submitted

    // Constructor — created when user submits code
    public Submission(int userId, int questionId, String code) {
        this.userId = userId;
        this.questionId = questionId;
        this.code = code;
        this.submittedAt = new Timestamp(System.currentTimeMillis());
    }

    // Setters — used to fill in results after execution
    public void setId(int id)                       { this.id = id; }
    public void setVerdict(String verdict)           { this.verdict = verdict; }
    public void setOutput(String output)             { this.output = output; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public void setTimeTakenMs(long timeTakenMs)     { this.timeTakenMs = timeTakenMs; }
    public void setSubmittedAt(Timestamp submittedAt) { this.submittedAt = submittedAt; }

    // Getters
    public int getId()               { return id; }
    public int getUserId()           { return userId; }
    public int getQuestionId()       { return questionId; }
    public String getCode()          { return code; }
    public String getVerdict()       { return verdict; }
    public String getOutput()        { return output; }
    public String getErrorMessage()  { return errorMessage; }
    public long getTimeTakenMs()     { return timeTakenMs; }
    public Timestamp getSubmittedAt() { return submittedAt; }
}
