package memorizer.model;
public class Flashcard {
    private String question;
    private String answer;
    private long lastTimeTaken= Long.MAX_VALUE;;

    public Flashcard(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    public String getQuestion() {
        return this.question;
    }

    public long getLastTimeTaken() {
        return this.lastTimeTaken;
    }

    public String getAnswer() {
        return this.answer;
    }
     public void setLastTimeTaken(long time) {
        this.lastTimeTaken = time;
    }
}
