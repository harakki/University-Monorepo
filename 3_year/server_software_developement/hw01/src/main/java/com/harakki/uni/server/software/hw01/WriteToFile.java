package com.harakki.uni.server.software.hw01;

import lombok.Getter;

import java.io.*;

@Getter
public class WriteToFile implements AutoCloseable {

    private final File file;
    private final BufferedWriter writer;
    private boolean isOpen;

    public WriteToFile(String path, String filename, boolean rewriteExisting) throws IOException {
        file = new File(path, filename);
        createNewFile(rewriteExisting);

        BufferedWriter tempWriter;
        try {
            tempWriter = new BufferedWriter(new FileWriter(file, true));
        } catch (IOException e) {
            throw new IOException("Error opening file " + file.getAbsolutePath(), e);
        }

        writer = tempWriter;
        isOpen = true;
    }

    private void createNewFile(boolean rewriteExisting) throws IOException {
        if (rewriteExisting && file.exists() && !file.delete()) {
            throw new IOException("Failed to delete existing file " + file.getAbsolutePath());
        }

        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            throw new IOException("Failed to create dirs for " + file.getAbsolutePath() + " file");
        }
        if (!file.exists() && !file.createNewFile()) {
            throw new IOException("Failed to create " + file.getAbsolutePath() + " file");
        }
    }

    public void append(String line) {
        if (!isOpen) {
            throw new IllegalStateException("File " + file.getAbsolutePath() + " is closed");
        }

        try {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            throw new UncheckedIOException("Error writing to file: " + file.getAbsolutePath(), e);
        }
    }

    @Override
    public void close() {
        if (isOpen) {
            try {
                writer.close();
            } catch (IOException e) {
                throw new UncheckedIOException("Error closing " + file.getAbsolutePath() + " file", e);
            } finally {
                isOpen = false;
            }
        }
    }

}
