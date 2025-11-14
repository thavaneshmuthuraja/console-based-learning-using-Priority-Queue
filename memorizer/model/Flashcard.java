package memorizer.model;

public class Flashcard {
    private String question;
    private String answer;
    private long lastTimeTaken; 

    public Flashcard(String question, String answer) {
        this.question = question;
        this.answer = answer;
        this.lastTimeTaken = 0;
    }

    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }

    public long getLastTimeTaken() { 
        return lastTimeTaken; 
    }

    public void setLastTimeTaken(long lastTimeTaken) { 
        this.lastTimeTaken = lastTimeTaken; 
    }
}
