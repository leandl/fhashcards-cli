package dev.flashcards.presentation.cli;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * Argumentos de um comando, já sem o nome do comando.
 *
 * <p>Aceita {@code --opcao valor} e {@code --opcao=valor}. O que não começa
 * com {@code --} é argumento posicional.
 *
 * <pre>
 * parse("Java", "--description", "Estudos")  → positionals=[Java], options={description=Estudos}
 * parse("--deck=1")                          → options={deck=1}
 * </pre>
 */
public final class CommandArguments {

    private static final String OPTION_PREFIX = "--";
    private static final char VALUE_SEPARATOR = '=';

    private final List<String> positionals;
    private final Map<String, String> options;

    private CommandArguments(List<String> positionals, Map<String, String> options) {
        this.positionals = Collections.unmodifiableList(positionals);
        this.options = Collections.unmodifiableMap(options);
    }

    // ---------- criação ----------

    public static CommandArguments parse(String... tokens) {
        return parse(List.of(tokens));
    }

    public static CommandArguments parse(List<String> tokens) {
        List<String> positionals = new ArrayList<>();
        Map<String, String> options = new LinkedHashMap<>();
        Iterator<String> iterator = tokens.iterator();

        while (iterator.hasNext()) {
            String token = iterator.next();
            if (token.startsWith(OPTION_PREFIX)) {
                putOption(options, token, iterator);
            } else {
                positionals.add(token);
            }
        }
        return new CommandArguments(positionals, options);
    }

    // ---------- posicionais ----------

    public String requiredPositional(int index, String name) {
        return optionalPositional(index).orElseThrow(
                () -> new InvalidCommandException("Argumento obrigatório ausente: <" + name + ">."));
    }

    public Optional<String> optionalPositional(int index) {
        return index < positionals.size()
                ? Optional.of(positionals.get(index))
                : Optional.empty();
    }

    public long requiredPositionalLong(int index, String name) {
        return toLong(requiredPositional(index, name), "<" + name + ">");
    }

    // ---------- opções ----------

    public String requiredOption(String name) {
        return optionalOption(name).orElseThrow(
                () -> new InvalidCommandException("Opção obrigatória ausente: " + OPTION_PREFIX + name + "."));
    }

    public Optional<String> optionalOption(String name) {
        return Optional.ofNullable(options.get(name));
    }

    public long requiredLongOption(String name) {
        return toLong(requiredOption(name), OPTION_PREFIX + name);
    }

    public Optional<Long> optionalLongOption(String name) {
        return optionalOption(name).map(value -> toLong(value, OPTION_PREFIX + name));
    }

    // ---------- validações que o handler pode pedir ----------

    /** Falha se houver opção fora da lista (ex.: typo {@code --dek 1}). */
    public void allowOptions(String... allowed) {
        Set<String> unknown = new TreeSet<>(options.keySet());
        unknown.removeAll(Set.of(allowed));
        if (!unknown.isEmpty()) {
            throw new InvalidCommandException("Opção desconhecida: " + OPTION_PREFIX
                    + String.join(", " + OPTION_PREFIX, unknown)
                    + ". Aceitas: " + describe(allowed));
        }
    }

    /** Falha se houver mais argumentos posicionais do que o comando usa. */
    public void allowPositionals(int max) {
        if (positionals.size() > max) {
            throw new InvalidCommandException("Argumentos demais: esperado no máximo " + max
                    + ", recebido " + positionals.size() + " " + positionals + ".");
        }
    }

    @Override
    public String toString() {
        return "CommandArguments{positionals=" + positionals + ", options=" + options + "}";
    }

    // ---------- internos ----------

    private record Option(String name, String value) { }

    private static void putOption(Map<String, String> options, String token, Iterator<String> remaining) {
        Option option = readOption(token, remaining);
        if (options.putIfAbsent(option.name(), option.value()) != null) {
            throw new InvalidCommandException(
                    "A opção " + OPTION_PREFIX + option.name() + " foi informada mais de uma vez.");
        }
    }

    private static Option readOption(String token, Iterator<String> remaining) {
        String body = token.substring(OPTION_PREFIX.length());
        int separator = body.indexOf(VALUE_SEPARATOR);
        return separator < 0
                ? new Option(requireName(body, token), nextValue(token, remaining))
                : new Option(requireName(body.substring(0, separator), token), body.substring(separator + 1));
    }

    private static String requireName(String name, String token) {
        if (name.isBlank()) {
            throw new InvalidCommandException("Opção inválida: '" + token + "'.");
        }
        return name;
    }

    private static String nextValue(String token, Iterator<String> remaining) {
        if (!remaining.hasNext()) {
            throw new InvalidCommandException("A opção " + token + " exige um valor.");
        }
        return remaining.next();
    }

    private static long toLong(String value, String label) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new InvalidCommandException(
                    "'" + value + "' não é um número inteiro válido para " + label + ".");
        }
    }

    private static String describe(String[] allowed) {
        return allowed.length == 0
                ? "nenhuma"
                : OPTION_PREFIX + String.join(", " + OPTION_PREFIX, allowed);
    }
}