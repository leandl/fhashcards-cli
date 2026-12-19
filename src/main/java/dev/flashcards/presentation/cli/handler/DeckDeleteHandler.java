package dev.flashcards.presentation.cli.handler;

import dev.flashcards.application.deck.DeckDeleteUseCase;
import dev.flashcards.domain.deck.Deck;
import dev.flashcards.presentation.cli.CommandArguments;
import dev.flashcards.presentation.cli.CommandHandler;
import dev.flashcards.presentation.cli.Terminal;

public final class DeckDeleteHandler implements CommandHandler {

    private final DeckDeleteUseCase deckDeleteUseCase;
    private final Terminal terminal;

    public DeckDeleteHandler(DeckDeleteUseCase deckDeleteUseCase, Terminal terminal) {
        this.deckDeleteUseCase = deckDeleteUseCase;
        this.terminal = terminal;
    }

    @Override
    public void handle(CommandArguments arguments) {
        arguments.allowPositionals(1);
        arguments.allowOptions();

        long id = arguments.requiredPositionalLong(0, "id");
        Deck deleted = deckDeleteUseCase.execute(id);

        terminal.println("Baralho excluído: [" + deleted.getId() + "] " + deleted.getName());
    }
}