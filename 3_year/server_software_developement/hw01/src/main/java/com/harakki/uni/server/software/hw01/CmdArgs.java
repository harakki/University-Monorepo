package com.harakki.uni.server.software.hw01;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Getter
@ToString
@EqualsAndHashCode
public class CmdArgs {

    /**
     * <p>Contains the list of files which will be processed.</p>
     */
    final List<String> files = new ArrayList<>();

    /**
     * <p>Contains the path to output directory.</p>
     * <i>Command line argument:</i> <code>-o</code>.
     */
    String savePath;

    /**
     * <p>Prefix, which will be added to each output file.</p>
     * <i>Command line argument:</i> <code>-p</code>.
     * <p><i>E.g., command line arg <code>-p test_</code> will generate files like .../test_file.txt.</i></p>
     */
    String prefix;

    /**
     * <p>Flag that controls should methods rewrite existing files (true) or append data at the EOF.</p>
     * <i>Command line argument:</i> <code>-a</code>.
     */
    boolean rewriteExisting = true;

    /**
     * <p>Flag that controls brief output in console.</p>
     * <i>Command line argument:</i> <code>-s</code>.
     * <p>Brief stats print only <i>number of elements</i> which was written into output files.</p>
     */
    boolean briefStats = false;

    /**
     * <p>Flag that controls full output in console.</p>
     * <i>Command line argument:</i> <code>-f</code>.
     * <p>Full stats print additional information for strings and numbers:</p>
     * <li><b>For numbers:</b> <i>min</i> and <i>max</i> values, <i>sum</i> and <i>middle</i> value;</li>
     * <li><b>For strings:</b> size of <i>shortest</i> and <i>longest</i> string.</li>
     */
    boolean fullStats = false;

    public CmdArgs(@NonNull String[] args) {
        if (args.length == 0) {
            printUsage();
        }

        for (int i = 0; i < args.length; i++) {
            if (args[i].startsWith("-")) {
                switch (args[i]) {
                    case "-o" -> savePath = validateArgumentParam(args[++i], "-o");
                    case "-p" -> prefix = validateArgumentParam(args[++i], "-p");
                    case "-a" -> rewriteExisting = false;
                    case "-b", "-s" -> briefStats = true;
                    case "-f" -> {
                        briefStats = true;
                        fullStats = true;
                    }
                    default -> throw new IllegalArgumentException("Unknown option: " + args[i]);
                }
            } else {
                files.add(args[i]);
            }
        }
    }

    private String validateArgumentParam(@NonNull String param, String arg) {
        if (param.startsWith("-")) {
            throw new IllegalArgumentException("Missing argument to '" + arg + "'");
        }
        return param;
    }

    private void printUsage() {
        System.out.println("Usage: hw02 [options] file...");
        System.out.println("Options:");
        System.out.println("  -o <dir>      Place the output files into <dir>.");
        System.out.println("  -p <prefix>   Add <prefix> to all outlut files.");
        System.out.println("  -a            Append output into existing files.");
        System.out.println("  -s, -b        Display the brief statistics.");
        System.out.println("  -f            Display the full statistics.");
    }

}
