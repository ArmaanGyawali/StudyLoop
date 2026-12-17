public class MultipleChoiceQuestion extends Question {

    private int correctOption;

    public MultipleChoiceQuestion(String questionText,int topicNumber,String[] answerChoices,int correctOption) {

        super(questionText, topicNumber, answerChoices);
        this.correctOption = correctOption;
    }

    @Override
    public boolean checkAnswer(int studentChoice) {
        return studentChoice == correctOption;
    }
}