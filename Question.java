public abstract class Question {

    //holds queestion text, topic number and answer options

    private String questionText;
    private int topicNumber;
    private String [] answerChoices;

    public Question(String questionText, int topicNumber, String[] answerChoices) {
        this.questionText = questionText;
        this.topicNumber = topicNumber;
        this.answerChoices = new String[answerChoices.length];

        //to make new array to external changes don't mess up choices

        for (int i=0; i< answerChoices.length; i++) {
            this.answerChoices[i] = answerChoices[i];
        }
    }
    public String getQuestionText() {
        return questionText;
    }
    public int getTopicNumber() {
        return topicNumber;

    }
    public int getOptionCount() {
        return answerChoices.length;

    }
    // uses 1 based numbering instead of starting from 0

    public String getOption(int optionNumber) {
        return answerChoices[optionNumber - 1];

    }
    
    // child class needs to write how to check answer 
    
    public abstract boolean checkAnswer(int studentChoice);

} 