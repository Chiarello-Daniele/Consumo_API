import static java.lang.IO.println;
import static java.lang.IO.readln;

import java.io.IOException;
import java.sql.SQLException;

void main() throws SQLException {
    API api = new API();
    PokemonDatabase db = new PokemonDatabase();

    while (true) {
        String input = readln("Inserire nome o id del Pokemon (exit per uscire): ");
        if (input == null) break;
        input = input.trim().toLowerCase();
        if (input.equals("exit")) break;
        if (input.isEmpty()) continue;

        try {

            Pokemon pokemon = db.find(input);
            if (pokemon != null) {
                println("[DATABASE] " + pokemon);
                continue;
            }
            pokemon = api.getPokemon(input);
            db.save(pokemon);
            println("[API] " + pokemon);
        } catch (IOException | SQLException e) {
            System.err.println(e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            break;
        }
    }
    db.close();
}
