package memorizer;

import memorizer.model.Flashcard;
import memorizer.service.CardLoader;
import memorizer.service.DatabaseConnection;
import memorizer.service.FileSelector;
import memorizer.service.ReviewSession;
import memorizer.util.Dialogs;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class App {
    private static Connection conn;
    private static int currentUserId = -1;
    private static String currentUsername = "";
    private static final FileSelector fileSelector = new FileSelector();
    private static final CardLoader cardLoader = new CardLoader();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::startApplication);
    }

    private static void startApplication() {
        conn = DatabaseConnection.getConnection();
        if (conn == null) {
            Dialogs.showError("Unable to establish database connection. Exiting application.");
            return;
        }

        Dialogs.showInfo("Database connected successfully!");

        boolean running = true;
        while (running) {
            Object[] options = {"Register", "Login", "Exit"};
            int choice = JOptionPane.showOptionDialog(
                    null,
                    "MEMORIZER FLASHCARD SYSTEM",
                    "Memorizer",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            if (choice == 0) {
                register();
            } else if (choice == 1) {
                login();
            } else {
                running = false;
            }
        }

        Dialogs.showInfo("Goodbye!");
        System.exit(0);
    }

    private static void register() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();

        panel.add(new JLabel("Username:"));
        panel.add(userField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);

        int result = JOptionPane.showConfirmDialog(
                null,
                panel,
                "Register",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            Dialogs.showWarning("Username and password cannot be empty.");
            return;
        }

        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO users(username, password) VALUES(?, ?)")) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
            Dialogs.showInfo("Registration successful!");
        } catch (SQLIntegrityConstraintViolationException e) {
            Dialogs.showWarning("Username already exists!");
        } catch (SQLException e) {
            Dialogs.showError("Registration failed: " + e.getMessage());
        }
    }

    private static void login() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();

        panel.add(new JLabel("Username:"));
        panel.add(userField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);

        int result = JOptionPane.showConfirmDialog(
                null,
                panel,
                "Login",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            Dialogs.showWarning("Username and password cannot be empty.");
            return;
        }

        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM users WHERE username=? AND password=?")) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                currentUserId = rs.getInt("id");
                currentUsername = username;
                Dialogs.showInfo("Login successful! Welcome, " + username + "!");
                userMenu();
            } else {
                Dialogs.showWarning("Invalid credentials!");
            }
        } catch (SQLException e) {
            Dialogs.showError("Login failed: " + e.getMessage());
        }
    }

    private static void userMenu() {
        boolean inMenu = true;
        while (inMenu) {
            Object[] options = {
                    "Upload flashcards from file",
                    "Create card set manually",
                    "Show existing sets",
                    "Review flashcards",
                    "Logout"
            };

            int choice = JOptionPane.showOptionDialog(
                    null,
                    "Flashcard Main Menu",
                    "Memorizer - " + currentUsername,
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            if (choice == 0) {
                uploadFlashcardsFromFile();
            } else if (choice == 1) {
                createCardSetWithManualEntry();
            } else if (choice == 2) {
                showSets();
            } else if (choice == 3) {
                review();
            } else {
                Dialogs.showInfo("Logged out!");
                currentUserId = -1;
                currentUsername = "";
                inMenu = false;
            }
        }
    }

    private static void createCardSetWithManualEntry() {
        String setName = promptForNonEmpty("Enter name for this card set:");
        if (setName == null) {
            return;
        }

        try {
            int setId = createCardSetInDb(setName);
            Dialogs.showInfo("Card set '" + setName + "' created!");
            addManualFlashcards(setId);
        } catch (SQLIntegrityConstraintViolationException e) {
            Dialogs.showWarning("A card set with that name already exists!");
        } catch (SQLException e) {
            Dialogs.showError("Failed to create card set: " + e.getMessage());
        }
    }

    private static void uploadFlashcardsFromFile() {
        String filePath = fileSelector.selectFile();

        if (filePath == null || filePath.trim().isEmpty()) {
            Dialogs.showWarning("No file selected.");
            return;
        }

        List<Flashcard> flashcards = cardLoader.loadFromFile(filePath);

        if (flashcards.isEmpty()) {
            Dialogs.showWarning("No valid flashcards found in the selected file.");
            return;
        }

        String setName = promptForNonEmpty("Enter name for this card set:");
        if (setName == null) {
            return;
        }

        try {
            int setId = createCardSetInDb(setName);
            int count = 0;
            for (Flashcard card : flashcards) {
                insertFlashcard(setId, card.getQuestion(), card.getAnswer());
                count++;
            }

            Dialogs.showInfo("Uploaded " + count + " flashcards to set '" + setName + "'.");
        } catch (SQLIntegrityConstraintViolationException e) {
            Dialogs.showWarning("A card set with that name already exists!");
        } catch (SQLException e) {
            Dialogs.showError("Failed to upload flashcards: " + e.getMessage());
        }
    }

    private static int createCardSetInDb(String setName) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO card_sets(user_id, set_name) VALUES(?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, currentUserId);
            ps.setString(2, setName);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve card set ID.");
    }

    private static void addManualFlashcards(int setId) throws SQLException {
    boolean adding = true;

    while (adding) {
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        JTextField questionField = new JTextField();
        JTextField answerField = new JTextField();

        panel.add(new JLabel("Question:"));
        panel.add(questionField);
        panel.add(new JLabel("Answer:"));
        panel.add(answerField);

        int result = JOptionPane.showConfirmDialog(
                null,
                panel,
                "Add Flashcard",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            break;
        }

        String question = questionField.getText().trim();
        String answer = answerField.getText().trim();

        if (question.isEmpty() || answer.isEmpty()) {
            Dialogs.showWarning("Both Question and Answer fields must be filled!");
            continue;
        }

        insertFlashcard(setId, question, answer);
        Dialogs.showInfo("Flashcard added successfully!");

        if (!Dialogs.confirm("Add another flashcard?", "Continue")) {
            adding = false;
        }
    }
}


    private static void insertFlashcard(int setId, String question, String answer) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO flashcards(set_id, question, answer) VALUES(?, ?, ?)")) {
            ps.setInt(1, setId);
            ps.setString(2, question);
            ps.setString(3, answer);
            ps.executeUpdate();
        }
    }

    private static void showSets() {
        try (PreparedStatement ps = conn.prepareStatement("SELECT set_name FROM card_sets WHERE user_id=?")) {
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();

            List<String> sets = new ArrayList<>();
            while (rs.next()) {
                sets.add(rs.getString("set_name"));
            }

            if (sets.isEmpty()) {
                Dialogs.showInfo("You have no card sets yet.");
                return;
            }

            String message = sets.stream()
                    .map(name -> "• " + name)
                    .collect(Collectors.joining("\n"));

            Dialogs.showInfo("Your card sets:\n\n" + message);
        } catch (SQLException e) {
            Dialogs.showError("Failed to retrieve sets: " + e.getMessage());
        }
    }

    private static void review() {
        try {
            int setId = chooseSet();
            if (setId == -1) {
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT question, answer FROM flashcards WHERE set_id=?"
            )) {
                ps.setInt(1, setId);
                ResultSet rs = ps.executeQuery();

                List<Flashcard> cards = new ArrayList<>();
                while (rs.next()) {
                    cards.add(new Flashcard(rs.getString("question"), rs.getString("answer")));
                }

                if (cards.isEmpty()) {
                    Dialogs.showInfo("No flashcards found in this set!");
                    return;
                }

                ReviewSession.startSession(cards);
            }
        } catch (SQLException e) {
            Dialogs.showError("Failed to start review: " + e.getMessage());
        }
    }

    private static int chooseSet() throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT id, set_name FROM card_sets WHERE user_id=?")) {
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();

            List<Integer> ids = new ArrayList<>();
            List<String> names = new ArrayList<>();
            while (rs.next()) {
                ids.add(rs.getInt("id"));
                names.add(rs.getString("set_name"));
            }

            if (ids.isEmpty()) {
                Dialogs.showInfo("No sets available! Create one first.");
                return -1;
            }

            String selectedName = (String) JOptionPane.showInputDialog(
                    null,
                    "Select a card set",
                    "Choose Set",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    names.toArray(new String[0]),
                    names.get(0)
            );

            if (selectedName == null) {
                return -1;
            }

            int index = names.indexOf(selectedName);
            return index >= 0 ? ids.get(index) : -1;
        }
    }

    private static String promptForInput(String message) {
        return Dialogs.prompt(message);
    }

    private static String promptForNonEmpty(String message) {
        while (true) {
            String input = promptForInput(message);
            if (input == null) {
                return null;
            }
            if (!input.trim().isEmpty()) {
                return input.trim();
            }
            Dialogs.showWarning("Input cannot be empty. Please try again.");
        }
    }
}
