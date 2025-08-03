package com.harakki.uni.server.software.hw02;

import lombok.NonNull;

public class Main {

    private static final Object consoleLock = new Object();
    private static final int THREAD_COUNT = 12;
    private static final int PROGRESS_BAR_LENGTH = 20;
    private static final int STEP_DELAY = 200;

    public static void main(String[] args) {
        System.out.print("\033[H\033[2J");
        System.out.flush();

        Thread[] threads = new Thread[THREAD_COUNT];
        for (int i = 0; i < THREAD_COUNT; i++) {
            final int threadNumber = i + 1;
            final int lineNumber = i + 1;
            Thread t = new Thread(() -> runProgress(threadNumber, lineNumber), "THREAD ID " + threadNumber);
            threads[i] = t;
            t.start();
        }

        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                System.err.println(e.getMessage());
            }
        }

        synchronized (consoleLock) {
            System.out.printf("\033[%d;1H", THREAD_COUNT + 2);
            System.out.flush();
        }
    }

    private static void runProgress(int threadNumber, int lineNumber) {
        long startTime = System.currentTimeMillis();

        for (int step = 0; step < PROGRESS_BAR_LENGTH; step++) {
            try {
                Thread.sleep(STEP_DELAY);
            } catch (InterruptedException e) {
                System.err.println(e.getMessage());
            }

            String progressBar = getProgressBar(step + 1);
            String line = String.format("Thread %d, \"%s\", [%s]", threadNumber, Thread.currentThread().getName(), progressBar);
            printAtLine(line, lineNumber);
        }

        long elapsed = System.currentTimeMillis() - startTime;
        String progressBar = getProgressBar(PROGRESS_BAR_LENGTH);
        String line = String.format("Thread %d, \"%s\", [%s], %d ms", threadNumber, Thread.currentThread().getName(), progressBar, elapsed);
        printAtLine(line, lineNumber);
    }

    @NonNull
    private static String getProgressBar(int progress) {
        return "#".repeat(Math.max(0, progress)) +
                " ".repeat(Math.max(0, Main.PROGRESS_BAR_LENGTH - progress));
    }

    private static void printAtLine(String text, int lineNumber) {
        synchronized (consoleLock) {
            System.out.printf("\033[%d;1H", lineNumber); // Move cursor to specific line (ANSI: ESC[<line>;<column>H)
            System.out.print("\033[2K"); // Clear line
            System.out.print(text);
            System.out.flush();
        }
    }

}
