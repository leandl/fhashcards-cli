package dev.flashcards.presentation.cli.handler;

import dev.flashcards.application.deck.DeckCreateUseCase;
import dev.flashcards.domain.deck.Deck;
import dev.flashcards.presentation.cli.CommandArguments;
import dev.flashcards.presentation.cli.CommandHandler;
import dev.flashcards.presentation.cli.Terminal;

public final class DeckCreateHandler implements CommandHandler {

    private static final String OPTION_DESCRIPTION = "description";
    private static final String DEFAULT_DESCRIPTION = "";

    private final DeckCreateUseCase deckCreateUseCase;
    private final Terminal terminal;

    public DeckCreateHandler(DeckCreateUseCase deckCreateUseCase, Terminal terminal) {
        this.deckCreateUseCase = deckCreateUseCase;
        this.terminal = terminal;
    }

    @Override
    public void handle(CommandArguments arguments) {
        arguments.allowPositionals(1);
        arguments.allowOptions(OPTION_DESCRIPTION);

        String name = arguments.requiredPositional(0, "nome");
        String description = arguments.optionalOption(OPTION_DESCRIPTION).orElse(DEFAULT_DESCRIPTION);

        Deck deckCreated = this.deckCreateUseCase.execute(name, description);
    
        terminal.println("Baralho criado: [" + deckCreated.getId() + "] " + deckCreated.getName());
    }
}