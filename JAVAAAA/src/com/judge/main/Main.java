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
