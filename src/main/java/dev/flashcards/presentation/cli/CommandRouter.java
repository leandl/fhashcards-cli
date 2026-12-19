package dev.flashcards.presentation.cli;

import java.util.List;
import java.util.Map;

public final class CommandRouter {

    private final Map<CliCommand, CommandHandler> handlers;

    public CommandRouter(Map<CliCommand, CommandHandler> handlers) {
        this.handlers = Map.copyOf(handlers);
    }

    public void route(List<String> tokens) {
        CliCommand command = CliCommand.match(tokens)
                .orElseThrow(() -> new InvalidCommandException(
                        "Comando desconhecido. Disponíveis:\n" + availableCommands()));

        CommandHandler handler = handlers.get(command);
        if (handler == null) {
            throw new IllegalStateException("Nenhum handler registrado para " + command);
        }

        List<String> rest = tokens.subList(command.words().size(), tokens.size());
        handler.handle(CommandArguments.parse(rest));
    }

    private String availableCommands() {
        StringBuilder usage = new StringBuilder();
        for (CliCommand command : CliCommand.values()) {
            usage.append("  ").append(command.usage()).append('\n');
        }
        return usage.toString();
    }
}