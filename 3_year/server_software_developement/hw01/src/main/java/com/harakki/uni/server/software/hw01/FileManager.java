package com.harakki.uni.server.software.hw01;

import lombok.NonNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;

public class FileManager implements AutoCloseable {

    private final Map<String, WriteToFile> files = new HashMap<>();

    public WriteToFile openFile(String path, String filename, boolean rewriteExisting) {
        String key = getKey(path, filename);

        files.computeIfAbsent(key, k -> {
            try {
                return new WriteToFile(path, filename, rewriteExisting);
            } catch (IOException e) {
                throw new UncheckedIOException("Failed to open file " + path, e);
            }
        });
        return files.get(key);
    }

    public boolean isFileOpen(String path, String filename) {
        WriteToFile file = files.get(getKey(path, filename));
        return file != null && file.isOpen();
    }

    public void appendToFile(String path, String filename, String line, boolean rewriteExisting) {
        openFile(path, filename, rewriteExisting).append(line);
    }

    public void closeFile(String path, String filename) {
        String key = getKey(path, filename);
        WriteToFile file = files.get(key);
        if (file != null) {
            file.close();
            files.remove(key);
        }
    }

    private String getKey(@NonNull String path, String filename) {
        return (path.endsWith("/") ? path : path + "/") + filename;
    }

    @Override
    public void close() {
        files.values().forEach(WriteToFile::close);
        files.clear();
    }

}
