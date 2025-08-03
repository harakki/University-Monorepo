package com.harakki.uni.server.software.hw01;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProcessInputFilesTest {

    @TempDir
    Path tempDir;

    @Test
    void testProcessInputFiles() throws IOException {
        Path inputFile = tempDir.resolve("input.txt");
        String inputData = String.join(System.lineSeparator(),
                "123",
                "45.67",
                "hello",
                "",
                "890",
                "world"
        ) + System.lineSeparator();
        Files.writeString(inputFile, inputData, StandardOpenOption.CREATE, StandardOpenOption.WRITE);

        String[] args = {
                inputFile.toString(),
                "-o", tempDir.toString(),
                "-p", "test_"
        };

        CmdArgs cmdArgs = new CmdArgs(args);
        ProcessInputFiles processor = new ProcessInputFiles(cmdArgs);
        processor.run();

        File integersFile = new File(tempDir.toString(), "test_integers.txt");
        File floatsFile = new File(tempDir.toString(), "test_floats.txt");
        File stringsFile = new File(tempDir.toString(), "test_strings.txt");

        assertTrue(integersFile.exists());
        assertTrue(floatsFile.exists());
        assertTrue(stringsFile.exists());

        String integersContent = Files.readString(integersFile.toPath());
        String floatsContent = Files.readString(floatsFile.toPath());
        String stringsContent = Files.readString(stringsFile.toPath());

        assertEquals("123" + System.lineSeparator() + "890" + System.lineSeparator(), integersContent);
        assertEquals("45.67" + System.lineSeparator(), floatsContent);
        assertEquals("hello" + System.lineSeparator() + "world" + System.lineSeparator(), stringsContent);
    }

}
