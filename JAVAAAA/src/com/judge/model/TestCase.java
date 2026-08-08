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
