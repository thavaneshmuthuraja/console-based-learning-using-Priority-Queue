package memorizer;

import memorizer.model.Flashcard;
import memorizer.service.CardLoader;
import memorizer.service.FileSelector;
import memorizer.service.ReviewSession;
import java.util.List;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        FileSelector fileSelector = new FileSelector();
        CardLoader loader = new CardLoader();

        System.out.println("--- Welcome to the Flashcard Memorizer! ---");
        System.out.println("Please select your flashcard file from the window that opens.");
        String filename = fileSelector.selectFile();
        if (filename == null) {
            System.out.println("No file selected. Exiting program.");
            return;
        }

        List<Flashcard> cards = loader.loadFromFile(filename);
        if (cards.isEmpty()) {
            System.out.println("Could not load flashcards. Please check the file and its content.");
            return;
        }

        boolean continueReview = true;
        while (continueReview) {

            ReviewSession session = new ReviewSession(cards);
            System.out.println("\nSession started! You have " + cards.size() + " cards to review.");

            while (!session.isSessionOver()) {
                Flashcard currentCard = session.getNextCard();
                boolean answeredCorrectly = false;

                long startTime = System.currentTimeMillis();
                for (int attempt = 1; attempt <= 3; attempt++) {
                    System.out.println("\nQuestion: " + currentCard.getQuestion());
                    System.out.print("Your answer (Attempt " + attempt + " of 3) or type 'skip': ");
                    String userAnswer = scanner.nextLine();

                    if (userAnswer.equalsIgnoreCase("skip")) {
                        System.out.println("Skipped!");
                        break;
                    }

                    if (userAnswer.equalsIgnoreCase(currentCard.getAnswer())) {
                        System.out.println("Correct! Great job. 👍");
                        answeredCorrectly = true;
                        break;
                    }

                    if (attempt < 3) {
                        System.out.println("Not quite, try again!");
                    }
                }

                if (!answeredCorrectly) {
                    System.out.println("You've used all 3 attempts. The correct answer was: " + currentCard.getAnswer());
                }
                long endTime = System.currentTimeMillis();
                long timeTaken = endTime - startTime;
                System.out.println("(Total time for this question: " + timeTaken / 1000.0 + " seconds)");
                 currentCard.setLastTimeTaken(timeTaken);

            }

            System.out.println("\n--- Session finished! All cards have been reviewed. ---");
            System.out.print("Do you want to review again? (yes/no): ");
            String choice = scanner.nextLine();

            if (!choice.equalsIgnoreCase("yes")) {
                continueReview = false;
            }

        }

        System.out.println("\n🎉 Great work! You’ve completed your study session!");
        scanner.close();
    }
}
