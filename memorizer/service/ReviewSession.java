package memorizer.service;

import memorizer.model.Flashcard;
import memorizer.util.Dialogs;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.stream.Collectors;

public class ReviewSession {

    private final PriorityQueue<Flashcard> reviewQueue;

    public ReviewSession(List<Flashcard> cards) {
        if (cards == null || cards.isEmpty()) {
            throw new IllegalArgumentException("Card list cannot be empty.");
        }

        Collections.shuffle(cards);
        this.reviewQueue = new PriorityQueue<>(
            Comparator.comparingLong(Flashcard::getLastTimeTaken).reversed()
        );
        this.reviewQueue.addAll(cards);
    }

    public Flashcard getNextCard() {
        return this.reviewQueue.poll();
    }

    public boolean isSessionOver() {
        return this.reviewQueue.isEmpty();
    }

    public void requeueCard(Flashcard card) {
        this.reviewQueue.add(card);
    }

    public static void startSession(List<Flashcard> cards) {
        if (cards == null || cards.isEmpty()) {
            Dialogs.showWarning("No cards available to review.");
            return;
        }

        boolean continueReview = true;

        while (continueReview) {
            ReviewSession session = new ReviewSession(cards);
            Dialogs.showInfo("Session started! You have " + cards.size() + " cards to review.");

            while (!session.isSessionOver()) {
                Flashcard card = session.getNextCard();
                if (card == null) {
                    break;
                }

                long startTime = System.currentTimeMillis();
                boolean answeredCorrectly = false;
                boolean wasSkipped = false;
                String correctAnswer = normalize(card.getAnswer());

                for (int attempt = 1; attempt <= 3; attempt++) {
                    String promptMessage = "Question: " + card.getQuestion() +
                            "\nAttempt " + attempt + " of 3" +
                            "\n(Type 'skip' to move on)";

                    String userAnswer = Dialogs.prompt(promptMessage);
                    if (userAnswer == null) {
                        Dialogs.showInfo("Session cancelled.");
                        return;
                    }

                    userAnswer = normalize(userAnswer);
                    if (userAnswer.isEmpty()) {
                        Dialogs.showWarning("Please enter an answer or type 'skip'.");
                        attempt--;
                        continue;
                    }

                    if (userAnswer.equals("skip")) {
                        wasSkipped = true;
                        Dialogs.showInfo("Skipped! Moving to next question...");
                        break;
                    }

                    if (userAnswer.equals(correctAnswer)) {
                        Dialogs.showInfo("Correct! Moving to next question...");
                        answeredCorrectly = true;
                        break;
                    } else if (attempt < 3) {
                        Dialogs.showWarning("Wrong! Try again.");
                    } else {
                        Dialogs.showInfo("Out of attempts. Correct answer: " + card.getAnswer());
                    }
                }

                long endTime = System.currentTimeMillis();
                long timeTaken = endTime - startTime;
                card.setLastTimeTaken(timeTaken);

                if (!wasSkipped) {
                    String summary = "Time taken: " + String.format("%.2f", timeTaken / 1000.0) + " seconds";
                    if (!answeredCorrectly) {
                        summary += "\nCard will be revisited later.";
                    }
                    Dialogs.showInfo(summary);
                }

                if (!answeredCorrectly && !wasSkipped) {
                    session.requeueCard(card);
                }
            }

            Dialogs.showInfo("Session finished! All cards reviewed once.");
            continueReview = Dialogs.confirm("Review again?", "Review Session");
        }

        Dialogs.showInfo("Great work! You've completed your study session!");
    }

    public String getQueueOrderSummary() {
        return reviewQueue.stream()
            .map(card -> "Q: " + card.getQuestion() + " | Time: " + card.getLastTimeTaken() + " ms")
            .collect(Collectors.joining("\n"));
    }

    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        String collapsed = value.trim().replaceAll("\\s+", " ");
        return collapsed.toLowerCase();
    }
}
