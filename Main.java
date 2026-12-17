
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Quiz quiz;

        try {
            quiz = new Quiz();
        } catch (FileNotFoundException | IllegalArgumentException error) {
            System.out.println("Could not load questions.");
            return;
        }

        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to StudyLoop!");

        while (!quiz.isFinished()) {
            Question question = quiz.getCurrentQuestion();
            System.out.println("\nQuestion " + (quiz.getAnsweredQuestions() + 1));

            int studentChoice = askQuestion(question, scanner);
            if (studentChoice == -1) {
                return;
            }

            showAnswer(quiz.submitAnswer(studentChoice));
        }

        System.out.println("Score: " + quiz.getQuizScore() + "/" + quiz.getTotalQuestions());
        System.out.println("Weakest subjects: " + quiz.getWeakSubjects());

        if (quiz.saveResult()) {
            System.out.println("Result saved!");
        } else {
            System.out.println("Could not save result.");
        }

        // practise questions answered incorrectly
        while (quiz.getWrongCount() > 0) {
            int remaining = quiz.getWrongCount();

            System.out.println("Questions remaining: " + remaining);
            System.out.print("Practise again? (Y/N): ");

            if (!scanner.hasNext() || !scanner.next().equalsIgnoreCase("Y")) {
                break;
            }

            for (int i = 0; i < remaining; i++) {
                int studentChoice = askQuestion(quiz.getPracticeQuestion(), scanner);
                if (studentChoice == -1) {
                    return;
                }

                showAnswer(quiz.submitPracticeAnswer(studentChoice));
            }

            if (quiz.getWrongCount() == 0) {
                System.out.println("All mistakes corrected!");
            }
        }

        scanner.close();
    }

    // displays question and gets student answer
    public static int askQuestion(Question question, Scanner scanner) {

        System.out.println(question.getQuestionText());

        for (int i = 1; i <= question.getOptionCount(); i++) {
            System.out.println(i + ". " + question.getOption(i));
        }

        System.out.print("Choose an answer: ");

        while (scanner.hasNext()) {
            if (scanner.hasNextInt()) {
                int studentChoice = scanner.nextInt();

                if (studentChoice >= 1 && studentChoice <= question.getOptionCount()) {
                    return studentChoice;
                }
            } else {
                scanner.next();
            }
            System.out.println("Choose a valid option.");
        }
        return -1;
    }

    public static void showAnswer(boolean correct) {
        if (correct) {
            System.out.println("Correct!");
        } else {
            System.out.println("Incorrect!");
        }
    }
}
