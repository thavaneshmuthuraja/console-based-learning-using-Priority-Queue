package memorizer.service;

import memorizer.model.Flashcard;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class ReviewSession {

    private PriorityQueue<Flashcard> reviewQueue;
    public ReviewSession(List<Flashcard> cards) {
        Collections.shuffle(cards);
        this.reviewQueue = new PriorityQueue<>(
            Comparator.comparingLong(Flashcard::getLastTimeTaken).reversed()
        );
        
        this.reviewQueue.addAll(cards);
    }
    public void requeueCard(Flashcard card) {
    reviewQueue.add(card);
    }
    public Flashcard getNextCard() {
        return this.reviewQueue.poll();
    }
    
    public boolean isSessionOver() {
        return this.reviewQueue.isEmpty();
    }
}
