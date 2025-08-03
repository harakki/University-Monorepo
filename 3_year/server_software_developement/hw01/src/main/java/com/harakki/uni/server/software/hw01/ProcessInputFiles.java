package com.harakki.uni.server.software.hw01;

import lombok.Getter;
import lombok.NonNull;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.UncheckedIOException;
import java.util.Scanner;

@Getter
public class ProcessInputFiles implements Runnable {

    private final CmdArgs cmdArgs;
    private final FileManager fileManager = new FileManager();
    private final Statistics statistics = new Statistics();

    public ProcessInputFiles(CmdArgs cmdArgs) {
        this.cmdArgs = cmdArgs;
    }

    @Override
    public void run() {
        for (String currentFile : cmdArgs.files) {
            File file = new File(currentFile);

            try (Scanner scanner = new Scanner(file)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    try {
                        parseLine(line);
                    } catch (Exception e) {
                        System.err.println("Error processing '" + line + "' line from file " + file.getAbsolutePath() + ": " + e.getMessage());
                    }
                }
            } catch (FileNotFoundException e) {
                throw new UncheckedIOException("File " + file.getAbsolutePath() + " is not found", e);
            } catch (Exception e) {
                System.err.println("Error processing file " + file.getAbsolutePath() + ": " + e.getMessage());
            }
        }
        if (cmdArgs.isBriefStats() || cmdArgs.isFullStats()) {
            statistics.print(cmdArgs.isFullStats());
        }
        fileManager.close();
    }

    private void parseLine(@NonNull String line) {
        if (line.isEmpty()) {
            return;
        }
        try {
            long intValue = Long.parseLong(line);
            fileManager.appendToFile(cmdArgs.savePath, cmdArgs.prefix + "integers.txt", Long.toString(intValue), cmdArgs.isRewriteExisting());
            statistics.addInteger(intValue);
            return;
        } catch (NumberFormatException ignored) {
        }
        try {
            double floatValue = Double.parseDouble(line);
            fileManager.appendToFile(cmdArgs.savePath, cmdArgs.prefix + "floats.txt", Double.toString(floatValue), cmdArgs.isRewriteExisting());
            statistics.addFloat(floatValue);
            return;
        } catch (NumberFormatException ignored) {
        }
        fileManager.appendToFile(cmdArgs.savePath, cmdArgs.prefix + "strings.txt", line, cmdArgs.isRewriteExisting());
        statistics.addString(line);
    }

    private static class Statistics {

        // Stats for integers
        private long countIntegers = 0;
        private long sumIntegers = 0;
        private long minInteger = Long.MAX_VALUE;
        private long maxInteger = Long.MIN_VALUE;

        // Stats for floats
        private long countFloats = 0;
        private double sumFloats = 0;
        private double minFloat = Double.POSITIVE_INFINITY;
        private double maxFloat = Double.NEGATIVE_INFINITY;

        // Stats for strings
        private long countStrings = 0;
        private int minStringLength = Integer.MAX_VALUE;
        private int maxStringLength = Integer.MIN_VALUE;

        public void addInteger(long value) {
            countIntegers++;
            sumIntegers += value;
            if (value < minInteger) {
                minInteger = value;
            }
            if (value > maxInteger) {
                maxInteger = value;
            }
        }

        public void addFloat(double value) {
            countFloats++;
            sumFloats += value;
            if (value < minFloat) {
                minFloat = value;
            }
            if (value > maxFloat) {
                maxFloat = value;
            }
        }

        public void addString(@NonNull String value) {
            countStrings++;
            int length = value.length();
            if (length < minStringLength) {
                minStringLength = length;
            }
            if (length > maxStringLength) {
                maxStringLength = length;
            }
        }

        public void print(boolean fullStats) {
            System.out.println("--- Stats ---");
            System.out.println("Integers number: " + countIntegers);
            System.out.println("Floats number: " + countFloats);
            System.out.println("Strings number: " + countStrings);

            if (fullStats) {
                if (countIntegers > 0) {
                    double avgInt = (double) sumIntegers / countIntegers;
                    System.out.println("Integers: min = " + minInteger + ", max = " + maxInteger + ", sum = " + sumIntegers + ", avg = " + avgInt);
                }
                if (countFloats > 0) {
                    double avgFloat = sumFloats / countFloats;
                    System.out.println("Floats: min = " + minFloat + ", max = " + maxFloat + ", sum = " + sumFloats + ", avg = " + avgFloat);
                }
                if (countStrings > 0) {
                    System.out.println("Strings: shortest length = " + minStringLength + ", longest length = " + maxStringLength);
                }
            }
        }

    }

}
