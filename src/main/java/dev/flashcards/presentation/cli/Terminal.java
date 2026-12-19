package dev.flashcards.presentation.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;

public final class Terminal {

    private final BufferedReader input;
    private final PrintStream output;

    public Terminal(BufferedReader input, PrintStream output) {
        this.input = input;
        this.output = output;
    }

    public void println(String message) {
        output.println(message);
    }

    public String ask(String prompt) {
        output.print(prompt);
        output.flush();
        try {
            String line = input.readLine();
            if (line == null) {
                throw new InvalidCommandException("Entrada encerrada.");
            }
            return line.trim();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}