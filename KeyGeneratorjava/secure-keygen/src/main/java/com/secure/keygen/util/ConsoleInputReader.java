package com.secure.keygen.util;

import java.util.Scanner;

/**
 * Utility class that wraps a {@link Scanner} and provides validated,
 * re-prompting input reads for integers within a range and non-blank text.
 */
public class ConsoleInputReader {

    private final Scanner scanner;

    public ConsoleInputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Repeatedly prompts until the user enters an integer within [min, max].
     */
    public int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("Please enter a number between " + min + " and " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    /**
     * Repeatedly prompts until the user enters a non-blank line of text.
     */
    public String readNonBlankLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            if (!line.trim().isEmpty()) {
                return line;
            }
            System.out.println("Input cannot be blank. Please try again.");
        }
    }

    public void close() {
        scanner.close();
    }
}
