package com.harakki.uni.server.software.hw01;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class WriteToFileTest {

    @TempDir
    Path tempDir;

    @Test
    void testAppendAndFileCreation() throws IOException {
        String path = tempDir.toString();
        String filename = "test.txt";

        try (WriteToFile writer = new WriteToFile(path, filename, true)) {
            assertTrue(writer.isOpen());
            writer.append("Hello, world!");
        }

        File file = new File(path, filename);
        assertTrue(file.exists());

        String content = Files.readString(file.toPath());
        assertEquals("Hello, world!" + System.lineSeparator(), content);
    }

    @Test
    void testAppendAfterCloseThrowsException() throws IOException {
        String path = tempDir.toString();
        String filename = "test.txt";

        WriteToFile writer = new WriteToFile(path, filename, true);
        writer.close();
        assertFalse(writer.isOpen());

        assertThrows(IllegalStateException.class, () -> writer.append("Should fail"));
    }

}
