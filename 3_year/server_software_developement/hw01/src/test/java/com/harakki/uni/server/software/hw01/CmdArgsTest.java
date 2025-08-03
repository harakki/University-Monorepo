package com.harakki.uni.server.software.hw01;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CmdArgsTest {

    @Test
    void testFilesAndOptions() {
        String[] args = {"input1.txt", "-o", "output", "-p", "prefix_", "-a", "-b", "-f", "input2.txt"};
        CmdArgs cmdArgs = new CmdArgs(args);

        assertEquals(2, cmdArgs.getFiles().size());
        assertEquals("input1.txt", cmdArgs.getFiles().get(0));
        assertEquals("input2.txt", cmdArgs.getFiles().get(1));

        assertEquals("output", cmdArgs.getSavePath());
        assertEquals("prefix_", cmdArgs.getPrefix());
        assertFalse(cmdArgs.isRewriteExisting());
        assertTrue(cmdArgs.isBriefStats());
        assertTrue(cmdArgs.isFullStats());
    }

    @Test
    void testMissingArgumentForOption() {
        String[] args = {"-o", "-p", "prefix"};
        Exception exception = assertThrows(IllegalArgumentException.class, () -> new CmdArgs(args));
        assertTrue(exception.getMessage().contains("Missing argument"));
    }

    @Test
    void testUnknownOption() {
        String[] args = {"-x"};
        Exception exception = assertThrows(IllegalArgumentException.class, () -> new CmdArgs(args));
        assertTrue(exception.getMessage().contains("Unknown option"));
    }

}
