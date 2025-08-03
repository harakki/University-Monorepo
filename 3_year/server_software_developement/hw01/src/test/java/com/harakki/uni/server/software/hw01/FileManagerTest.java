package com.harakki.uni.server.software.hw01;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void testOpenFileAndAppend() throws IOException {
        FileManager fileManager = new FileManager();
        String path = tempDir.toString();
        String filename = "file.txt";

        assertFalse(fileManager.isFileOpen(path, filename));

        fileManager.appendToFile(path, filename, "Test line", true);
        assertTrue(fileManager.isFileOpen(path, filename));

        fileManager.closeFile(path, filename);
        assertFalse(fileManager.isFileOpen(path, filename));

        File file = new File(path, filename);
        String content = Files.readString(file.toPath());
        assertEquals("Test line" + System.lineSeparator(), content);
    }

    @Test
    void testCloseAllFiles() {
        FileManager fileManager = new FileManager();
        String path = tempDir.toString();
        String filename1 = "file1.txt";
        String filename2 = "file2.txt";

        fileManager.appendToFile(path, filename1, "Line1", true);
        fileManager.appendToFile(path, filename2, "Line2", true);

        fileManager.close();
        assertFalse(fileManager.isFileOpen(path, filename1));
        assertFalse(fileManager.isFileOpen(path, filename2));
    }

}
