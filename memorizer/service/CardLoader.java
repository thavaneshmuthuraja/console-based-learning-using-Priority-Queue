package memorizer.service;

import memorizer.model.Flashcard;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class CardLoader {

    public List<Flashcard> loadFromFile(String filename) {
        List<Flashcard> loadedCards = new ArrayList<>();

        if (filename == null || filename.trim().isEmpty()) {
            return loadedCards;
        }

        Path path = Paths.get(filename);

        try {
            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                String[] parts = line.split(";", 2);
                if (parts.length == 2) {
                    loadedCards.add(new Flashcard(parts[0], parts[1]));
                }
            }
        } catch (IOException e) {
            // This empty catch block handles file errors 
        }

        return loadedCards;
    }
}
