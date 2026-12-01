import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PokemonDatabase {
    private final Connection connection;

    public PokemonDatabase() throws SQLException {
        this.connection = DriverManager.getConnection("jdbc:sqlite:pokemon.db");
        try (Statement st = connection.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS pokemon (
                        id    INTEGER PRIMARY KEY,
                        name  TEXT NOT NULL UNIQUE,
                        type1 TEXT NOT NULL,
                        type2 TEXT
                    )""");
        }
    }

    public Pokemon find(String nameOrId) throws SQLException {
        boolean isId = nameOrId.chars().allMatch(Character::isDigit);
        String sql = "SELECT id, name, type1, type2 FROM pokemon WHERE "
                + (isId ? "id = ?" : "name = ?");

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (isId) {
                ps.setInt(1, Integer.parseInt(nameOrId));
            } else {
                ps.setString(1, nameOrId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Pokemon.fromDb(rs.getInt("id"), rs.getString("name"),
                            rs.getString("type1"), rs.getString("type2"));
                }
            }
        }
        return null;
    }

    public void save(Pokemon pokemon) throws SQLException {
        String sql = "INSERT OR IGNORE INTO pokemon (id, name, type1, type2) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, pokemon.id());
            ps.setString(2, pokemon.name());
            ps.setString(3, pokemon.type1());
            ps.setString(4, pokemon.type2());
            ps.executeUpdate();
        }
    }

    public void close() throws SQLException {
        connection.close();
    }
}
