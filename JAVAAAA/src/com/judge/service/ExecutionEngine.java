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

            // Wait max 10 seconds for compilation to finish
            boolean finished = compileProcess.waitFor(10, TimeUnit.SECONDS);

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
            } else {
                // Close stdin even when no input, so program doesn't wait
                runProcess.getOutputStream().close();
            }

            // ── STEP 3b: Wait max 2 seconds for program to finish ──
            boolean finished = runProcess.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            if (!finished) {
                // Program is still running after 2 seconds → infinite loop
                runProcess.destroyForcibly();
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
