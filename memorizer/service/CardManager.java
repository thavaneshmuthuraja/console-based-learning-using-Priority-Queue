package memorizer.service;

import memorizer.model.Flashcard;
import memorizer.model.User;
import java.sql.*;
import java.util.*;

public class CardManager {
    private Connection conn;

    public CardManager() {
        this.conn = DatabaseConnection.getConnection();
        if (this.conn == null) {
            throw new IllegalStateException("Database connection is not available.");
        }
        createTables();
    }

    private void createTables() {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS card_sets (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    user_id INT,
                    set_name VARCHAR(100),
                    FOREIGN KEY (user_id) REFERENCES users(id)
                )
            """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS flashcards (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    set_id INT,
                    question TEXT,
                    answer TEXT,
                    FOREIGN KEY (set_id) REFERENCES card_sets(id)
                )
            """);
        } catch (SQLException e) {
            System.out.println("[❌] Table creation failed: " + e.getMessage());
        }
    }

    public void createCardSet(User user, String setName) {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO card_sets(user_id, set_name) VALUES (?, ?)")) {
            ps.setInt(1, user.getId());
            ps.setString(2, setName);
            ps.executeUpdate();
            System.out.println("\n[✅] Card set '" + setName + "' created successfully!\n");
        } catch (SQLException e) {
            System.out.println("[❌] Error creating card set: " + e.getMessage());
        }
    }

    public List<String> getUserSets(User user) {
        List<String> sets = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT set_name FROM card_sets WHERE user_id=?")) {
            ps.setInt(1, user.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) sets.add(rs.getString("set_name"));
        } catch (SQLException e) {
            System.out.println("[❌] Error fetching sets: " + e.getMessage());
        }
        return sets;
    }

    public int getSetId(User user, String setName) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM card_sets WHERE user_id=? AND set_name=?")) {
            ps.setInt(1, user.getId());
            ps.setString(2, setName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (SQLException e) {
            System.out.println("[❌] Error fetching set id: " + e.getMessage());
        }
        return -1;
    }

    public void addFlashcard(int setId, String question, String answer) {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO flashcards(set_id, question, answer) VALUES (?, ?, ?)")) {
            ps.setInt(1, setId);
            ps.setString(2, question);
            ps.setString(3, answer);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[❌] Error adding flashcard: " + e.getMessage());
        }
    }

    public List<Flashcard> getCards(int setId) {
        List<Flashcard> cards = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT question, answer FROM flashcards WHERE set_id=?")) {
            ps.setInt(1, setId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cards.add(new Flashcard(rs.getString("question"), rs.getString("answer")));
            }
        } catch (SQLException e) {
            System.out.println("[❌] Error loading cards: " + e.getMessage());
        }
        return cards;
    }
}
