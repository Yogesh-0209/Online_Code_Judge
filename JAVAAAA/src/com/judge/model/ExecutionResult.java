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
