
public class TrueFalseQuestion extends Question {

    private boolean correctAnswer;

    public TrueFalseQuestion(String questionText, int topicNumber, boolean correctAnswer) {
        super(questionText, topicNumber, new String[]{"True", "False"});

        this.correctAnswer = correctAnswer;

    }

    @Override
    public boolean checkAnswer(int studentChoice) {
        if (correctAnswer) {
            return studentChoice == 1;
        } else {
            return studentChoice == 2;
        }
    }

}
