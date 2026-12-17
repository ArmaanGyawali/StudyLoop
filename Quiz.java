
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class Quiz {

    // keeps track of score, how many questions done, and weakest topic (-1 means none yet)
    private int quizScore = 0;
    private int answeredQuestions = 0;
    private int weakTopic = -1;

    private String[] topicNames = {
        "Mathematics", "Physics", "Java", "OOP", "Python"
    };

    private int[] topicMistakes = new int[topicNames.length];
    private Question[] quizQuestions;

    // stores questions answered incorrectly
    private Question[] wrongQuestions = new Question[10];
    private int wrongCount = 0;

    public Quiz() throws FileNotFoundException {
        quizQuestions = readQuestions("questions.txt");
    }

    // reads a text file line by line and turns each line into a Question object
    private Question[] readQuestions(String fileName) throws FileNotFoundException {

        Question[] questions = new Question[10];

        try (Scanner reader = new Scanner(new File(fileName))) {
            for (int i = 0; i < questions.length; i++) {

                if (!reader.hasNextLine()) {
                    throw new IllegalArgumentException("Missing questions.");
                }

                // splits line by | so we can read each piece separately
                String[] parts = reader.nextLine().split("\\|");

                if (parts.length < 4) {
                    throw new IllegalArgumentException("Invalid question.");
                }

                int topicNumber = Integer.parseInt(parts[0]);
                String type = parts[1];
                String questionText = parts[2];
                int correctOption = Integer.parseInt(parts[3]);

                // makes sure questions come in topic order 2 per topic
                if (topicNumber != i / 2) {
                    throw new IllegalArgumentException("Wrong subject order.");
                }

                if (type.equals("MC")) {

                    // everything after index 3 is an answer option
                    String[] options = new String[parts.length - 4];

                    for (int j = 0; j < options.length; j++) {
                        options[j] = parts[j + 4];
                    }

                    questions[i] = new MultipleChoiceQuestion(
                            questionText, topicNumber, options, correctOption);

                } else if (type.equals("TF")) {

                    // 1 means true, anything else (2) means false
                    questions[i] = new TrueFalseQuestion(
                            questionText, topicNumber, correctOption == 1);

                } else {
                    throw new IllegalArgumentException("Unknown question type.");
                }
            }
        }
        return questions;
    }

    // gives the next question depending on where the student is in the quiz
    public Question getCurrentQuestion() {
        if (isFinished()) {
            return null;
        }
        return quizQuestions[answeredQuestions];
    }

    // checks if student choice is right and updates score or mistake count
    public boolean submitAnswer(int studentChoice) {

        Question question = getCurrentQuestion();

        // stops if number picked isn't one of the choices
        if (question == null || studentChoice < 1
                || studentChoice > question.getOptionCount()) {
            return false;
        }

        boolean isCorrect = question.checkAnswer(studentChoice);

        if (isCorrect) {
            quizScore++;
        } else {
            // saves wrong questions for practice

            wrongQuestions[wrongCount] = question;
            wrongCount++;

            // only count mistakes during the first 10 questions
            topicMistakes[question.getTopicNumber()]++;
        }

        answeredQuestions++;

        if (isFinished()) {
            findWeakTopic();
        }

        return isCorrect;
    }

    // checks which topic had the most wrong answers
    private void findWeakTopic() {
        int mostMistakes = 0;

        for (int i = 0; i < topicMistakes.length; i++) {
            if (topicMistakes[i] > mostMistakes) {
                mostMistakes = topicMistakes[i];
                weakTopic = i;
            }
        }
    }

    // finds all subjects with the most mistakes
    public String getWeakSubjects() {

        if (weakTopic == -1) {
            return "None";
        }

        String subjects = "";

        for (int i = 0; i < topicMistakes.length; i++) {
            if (topicMistakes[i] == topicMistakes[weakTopic]) {
                if (!subjects.isEmpty()) {
                    subjects += ", ";
                }
                subjects += topicNames[i];
            }
        }
        return subjects;
    }

    // gets the first wrong question for practice
    public Question getPracticeQuestion() {
        return wrongQuestions[0];
    }

    // removes correct answers and keeps wrong ones for next round
    public boolean submitPracticeAnswer(int studentChoice) {

        Question question = getPracticeQuestion();

        if (question == null || studentChoice < 1
                || studentChoice > question.getOptionCount()) {
            return false;
        }

        boolean isCorrect = question.checkAnswer(studentChoice);

        // moves remaining questions one position forward
        for (int i = 0; i < wrongCount - 1; i++) {
            wrongQuestions[i] = wrongQuestions[i + 1];
        }

        if (isCorrect) {
            wrongCount--;
            wrongQuestions[wrongCount] = null;
        } else {
            wrongQuestions[wrongCount - 1] = question;
        }

        return isCorrect;
    }

    public int getQuizScore() {
        return quizScore;
    }

    public int getAnsweredQuestions() {
        return answeredQuestions;
    }

    public int getTotalQuestions() {
        return quizQuestions.length;
    }

    public int getWrongCount() {
        return wrongCount;
    }

    public boolean isFinished() {
        return answeredQuestions >= quizQuestions.length;
    }

    // writes final score and revision topic to results.txt
    public boolean saveResult() {

        if (!isFinished()) {
            return false;
        }

        // true means add to the end of the file instead of wiping old results
        try (FileWriter resultFile = new FileWriter("results.txt", true)) {

            resultFile.write("Score: " + quizScore + "/" + getTotalQuestions() + "\n");
            resultFile.write("Revision topic: " + getWeakSubjects() + "\n");
            resultFile.write("----------------\n");

            return true;

        } catch (IOException error) {
            return false;
        }
    }
}
