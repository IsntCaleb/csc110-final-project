// One puzzle (Cash Register, Safe, or Color Panel). Knows its question, its answer,
// and whether it has been solved.
public class Puzzle {
    private String name;
    private String roomName;
    private String question;
    private String answer;
    private boolean solved;

    public Puzzle(String name, String roomName, String question, String answer) {
        this.name = name;
        this.roomName = roomName;
        this.question = question;
        this.answer = answer;
        this.solved = false;
    }

    public String getName() {
        return name;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean isSolved() {
        return solved;
    }

    // Extra spaces and upper/lower case don't matter: " yellow " counts as "Yellow".
    public boolean isCorrect(String guess) {
        return guess.trim().equalsIgnoreCase(answer);
    }

    public void markSolved() {
        solved = true;
    }
}
