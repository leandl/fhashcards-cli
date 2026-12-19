package dev.flashcards.infrastructure.repositories.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import dev.flashcards.domain.deck.Deck;
import dev.flashcards.infrastructure.database.DatabaseConnection;
import dev.flashcards.infrastructure.database.PersistenceException;
import dev.flashcards.infrastructure.repositories.interfaces.DeckRepository;

public final class SqliteDeckRepository implements DeckRepository {

    private static final String INSERT_SQL = """
        INSERT INTO decks (name, description, created_at, updated_at)
        VALUES (?, ?,
                strftime('%Y-%m-%dT%H:%M:%S', 'now', 'localtime'),
                strftime('%Y-%m-%dT%H:%M:%S', 'now', 'localtime'))
        RETURNING id, name, description, created_at, updated_at
        """;

    private static final String UPDATE_SQL = """
        UPDATE decks
        SET name = ?,
            description = ?,
            updated_at = strftime('%Y-%m-%dT%H:%M:%S', 'now', 'localtime')
        WHERE id = ?
        RETURNING id, name, description, created_at, updated_at
        """;

    private static final String DELETE_SQL = """
        DELETE FROM decks
        WHERE id = ?
        """;

    private static final String FIND_BY_ID_SQL = """
        SELECT id, name, description, created_at, updated_at
        FROM decks
        WHERE id = ?
        """;

    private static final String FIND_ALL_SQL = """
        SELECT id, name, description, created_at, updated_at
        FROM decks
        ORDER BY id
        """;

    private static final String EXISTS_BY_NAME_SQL = """
        SELECT 1
        FROM decks
        WHERE name = ?
        """;

    private final DatabaseConnection databaseConnection;

    public SqliteDeckRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public Deck create(Deck deck) {
        try (
            Connection connection = databaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(INSERT_SQL)
        ) {
            statement.setString(1, deck.getName());
            statement.setString(2, deck.getDescription());
            return queryRequired(statement);
        } catch (SQLException exception) {
            throw new PersistenceException("Falha ao criar o baralho.", exception);
        }
    }

    @Override
    public Deck update(long id, Deck deck) {
        try (
            Connection connection = databaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)
        ) {
            statement.setString(1, deck.getName());
            statement.setString(2, deck.getDescription());
            statement.setLong(3, id);
            return queryRequired(statement);
        } catch (SQLException exception) {
            throw new PersistenceException("Falha ao atualizar o baralho.", exception);
        }
    }

    @Override
    public void remove(long id) {
        try (
            Connection connection = databaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(DELETE_SQL)
        ) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new PersistenceException("Falha ao remover o baralho.", exception);
        }
    }

    @Override
    public Optional<Deck> findById(long id) {
        try (
            Connection connection = databaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(FIND_BY_ID_SQL)
        ) {
            statement.setLong(1, id);
            return queryOne(statement);
        } catch (SQLException exception) {
            throw new PersistenceException("Falha ao buscar o baralho.", exception);
        }
    }

    @Override
    public List<Deck> findAll() {
        try (
            Connection connection = databaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(FIND_ALL_SQL)
        ) {
            return queryAll(statement);
        } catch (SQLException exception) {
            throw new PersistenceException("Falha ao listar os baralhos.", exception);
        }
    }

    @Override
    public boolean existsByName(String name) {
        try (
            Connection connection = databaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(EXISTS_BY_NAME_SQL)
        ) {
            statement.setString(1, name);
            return hasRow(statement);
        } catch (SQLException exception) {
            throw new PersistenceException("Falha ao verificar o nome do baralho.", exception);
        }
    }

    private Deck queryRequired(PreparedStatement statement) throws SQLException {
        return queryOne(statement).orElseThrow(
            () -> new SQLException("O banco não retornou o baralho esperado."));
    }

    private Optional<Deck> queryOne(PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
        }
    }

    private List<Deck> queryAll(PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            List<Deck> decks = new ArrayList<>();
            while (resultSet.next()) {
                decks.add(mapRow(resultSet));
            }
            return decks;
        }
    }

    private boolean hasRow(PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next();
        }
    }

    private Deck mapRow(ResultSet resultSet) throws SQLException {
        return Deck.restore(
            resultSet.getLong("id"),
            resultSet.getString("name"),
            resultSet.getString("description"),
            LocalDateTime.parse(resultSet.getString("created_at")),
            LocalDateTime.parse(resultSet.getString("updated_at"))
        );
    }
}