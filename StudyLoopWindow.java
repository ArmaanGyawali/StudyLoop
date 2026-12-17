
import java.awt.*;
import java.io.IOException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// Graphical interface only. Quiz.java still handles the quiz rules and results.
public class StudyLoopWindow extends JPanel {

    private static final Color BG = new Color(0xEEF2F4);
    private static final Color WHITE = Color.WHITE;
    private static final Color INK = new Color(0x182C35);
    private static final Color MUTED = new Color(0x5E717A);
    private static final Color TEAL = new Color(0x087F77);
    private static final Color GREEN = new Color(0xE2F3E9);
    private static final Color RED = new Color(0xFBE6E6);
    private static final Color BORDER = new Color(0xDCE5E9);

    private Quiz quiz;
    private Question question;
    private boolean saved;
    private int roundNumber;
    private int roundSize;
    private boolean practicing;
    private int practiceIndex;
    private final String[] subjects = {"Mathematics", "Physics", "Java", "OOP", "Python"};
    private final int[] attempted = new int[subjects.length];
    private final int[] correctAnswers = new int[subjects.length];

    private JPanel body = new JPanel(new BorderLayout(0, 18));
    private JLabel progressText = label("", 13, MUTED, false);
    private JLabel scoreText = label("", 36, INK, true);
    private JLabel focusText = label("", 13, TEAL, true);
    private JProgressBar progress = new JProgressBar();
    private JLabel[] subjectStatus;
    private JButton[] options;
    private JLabel feedback;
    private JButton next;

    public StudyLoopWindow() throws IOException {
        quiz = new Quiz();
        setLayout(new BorderLayout(20, 24));
        setBackground(BG);
        setBorder(new EmptyBorder(28, 32, 28, 32));

        // Header and progress
        JPanel header = new JPanel(new BorderLayout(24, 12));
        header.setOpaque(false);
        JPanel brand = stack();
        brand.add(label("StudyLoop", 32, INK, true));
        brand.add(label("Adaptive quiz · Five subjects", 14, MUTED, false));
        header.add(brand, BorderLayout.WEST);

        JButton restart = button("New session", WHITE, INK);
        restart.addActionListener(event -> restartQuiz());
        header.add(restart, BorderLayout.EAST);

        JPanel progressBox = stack();
        progressBox.add(progressText);
        progressBox.add(Box.createVerticalStrut(7));
        progress.setForeground(TEAL);
        progress.setBackground(BORDER);
        progress.setBorderPainted(false);
        progress.setAlignmentX(LEFT_ALIGNMENT);
        progress.setPreferredSize(new Dimension(0, 9));
        progressBox.add(progress);
        header.add(progressBox, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Main question card and subject summary
        body.setBackground(WHITE);
        body.setBorder(new EmptyBorder(18, 28, 16, 28));

        add(body, BorderLayout.CENTER);
        add(createSidebar(), BorderLayout.EAST);
        showQuestion();
    }

    private JPanel createSidebar() {
        JPanel side = stack();
        side.setOpaque(true);
        side.setBackground(WHITE);
        side.setBorder(new EmptyBorder(24, 22, 24, 22));
        side.setPreferredSize(new Dimension(255, 0));

        side.add(label("Your score", 14, MUTED, true));
        side.add(Box.createVerticalStrut(5));
        side.add(scoreText);
        side.add(label("Correct so far", 13, MUTED, false));
        side.add(Box.createVerticalStrut(26));
        side.add(label("Assessment by subject", 14, INK, true));
        side.add(Box.createVerticalStrut(14));

        subjectStatus = new JLabel[subjects.length];
        for (int i = 0; i < subjectStatus.length; i++) {
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.add(label(subjects[i], 14, INK, false),
                    BorderLayout.WEST);
            subjectStatus[i] = label("—", 13, MUTED, true);
            row.add(subjectStatus[i], BorderLayout.EAST);
            row.setMaximumSize(new Dimension(1000, 30));
            side.add(row);
            side.add(Box.createVerticalStrut(10));
        }

        side.add(Box.createVerticalStrut(18));
        side.add(label("Questions to practise", 14, INK, true));
        side.add(Box.createVerticalStrut(8));
        side.add(focusText);
        side.add(Box.createVerticalGlue());
        return side;
    }

    private void updateStats() {
        if (practicing) {
            progress.setMaximum(roundSize);
            progress.setValue(practiceIndex);
            progressText.setText("Practice: " + practiceIndex + " of " + roundSize + " answered");
            scoreText.setText((roundSize - quiz.getWrongCount()) + " / " + roundSize);
            focusText.setText(String.valueOf(quiz.getWrongCount()));
            return;
        }

        int count = quiz.getAnsweredQuestions();
        int total = quiz.getTotalQuestions();
        progress.setMaximum(total);
        progress.setValue(count);
        progressText.setText(count + " of " + total + " questions answered");
        scoreText.setText(quiz.getQuizScore() + " / " + total);

        for (int i = 0; i < subjectStatus.length; i++) {
            if (attempted[i] == 0) {
                subjectStatus[i].setText("—");
            } else {
                int correct = correctAnswers[i];
                subjectStatus[i].setText(correct + "/" + attempted[i]);
                subjectStatus[i].setForeground(correct == attempted[i] ? TEAL : MUTED);
            }
        }

        if (!quiz.isFinished()) {
            focusText.setText("After the quiz");
        } else {
            focusText.setText(String.valueOf(quiz.getWrongCount()));
        }
    }

    private void showQuestion() {
        if (practicing) {
            question = quiz.getPracticeQuestion();
        } else {
            question = quiz.getCurrentQuestion();
        }
        body.removeAll();

        int number = quiz.getAnsweredQuestions() + 1;

        JPanel content = stack();

        String heading = "ASSESSMENT    /    " + number + " OF " + quiz.getTotalQuestions();
        if (practicing) {
            heading = "PRACTICE ROUND " + roundNumber + "    /    " + (practiceIndex + 1) + " OF " + roundSize;
        }
        content.add(label(heading, 12, TEAL, true));
        content.add(Box.createVerticalStrut(10));
        content.add(label(subjects[question.getTopicNumber()], 16, MUTED, true));
        content.add(Box.createVerticalStrut(8));

        JTextArea prompt = new JTextArea(question.getQuestionText());
        prompt.setFont(new Font("SansSerif", Font.BOLD, 25));
        prompt.setForeground(INK);
        prompt.setEditable(false);
        prompt.setFocusable(false);
        prompt.setOpaque(false);
        prompt.setLineWrap(true);
        prompt.setWrapStyleWord(true);
        prompt.setAlignmentX(LEFT_ALIGNMENT);
        prompt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));
        prompt.setMinimumSize(new Dimension(0, 86));
        prompt.setPreferredSize(new Dimension(400, 86));
        content.add(prompt);
        content.add(Box.createVerticalStrut(8));

        options = new JButton[question.getOptionCount()];
        JPanel choices = new JPanel(new GridLayout(options.length, 1, 0, 8));
        choices.setOpaque(false);
        choices.setAlignmentX(LEFT_ALIGNMENT);
        int choicesHeight = 42 * options.length + 8 * (options.length - 1);
        choices.setMinimumSize(new Dimension(0, choicesHeight));
        choices.setPreferredSize(new Dimension(400, choicesHeight));
        choices.setMaximumSize(new Dimension(Integer.MAX_VALUE, choicesHeight));

        for (int i = 0; i < options.length; i++) {
            final int choice = i + 1;
            options[i] = button((char) (65 + i) + ".    " + question.getOption(choice), BG, INK);
            options[i].setHorizontalAlignment(SwingConstants.LEFT);
            options[i].addActionListener(event -> chooseAnswer(choice));
            choices.add(options[i]);
        }

        content.add(choices);
        content.add(Box.createVerticalGlue());
        body.add(content, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        feedback = label("Choose one answer.", 14, MUTED, false);
        footer.add(feedback, BorderLayout.CENTER);
        next = button("Continue  →", BG, MUTED);
        next.setEnabled(false);
        next.addActionListener(event -> continueQuiz());
        footer.add(next, BorderLayout.EAST);
        body.add(footer, BorderLayout.SOUTH);

        updateStats();
        refresh();
    }

    private void continueQuiz() {
        if (practicing && practiceIndex < roundSize) {
            showQuestion();
        } else if (quiz.isFinished()) {
            practicing = false;
            showResults();
        } else {
            showQuestion();
        }
    }

    private void chooseAnswer(int choice) {
        if (next.isEnabled()) {
            return;
        }

        // Practice is separate from the saved quiz score.
        boolean correct;
        if (practicing) {
            correct = quiz.submitPracticeAnswer(choice);
            practiceIndex++;
        } else {
            correct = quiz.submitAnswer(choice);
            int topic = question.getTopicNumber();
            attempted[topic]++;
            if (correct) {
                correctAnswers[topic]++;
            }
        }

        int correctOption = 0;
        for (int i = 0; i < options.length; i++) {
            options[i].setEnabled(false);

            if (question.checkAnswer(i + 1)) {
                options[i].setBackground(GREEN);
                correctOption = i + 1;
            } else if (choice == i + 1) {
                options[i].setBackground(RED);
            }
        }

        feedback.setText(correct ? "Correct! Nice work."
                : "Correct answer: " + (char) (64 + correctOption));
        feedback.setForeground(correct ? TEAL : new Color(0xB74242));

        updateStats();
        if (practicing) {
            if (practiceIndex == roundSize) {
                next.setText("Practice results");
            }
        } else if (quiz.isFinished()) {
            saved = quiz.saveResult();
            next.setText("View results");
        }
        next.setBackground(TEAL);
        next.setForeground(WHITE);
        next.setEnabled(true);
        refresh();
    }

    private void startPractice() {
        roundSize = quiz.getWrongCount();
        if (roundSize == 0) {
            return;
        }
        roundNumber++;
        practicing = true;
        practiceIndex = 0;
        showQuestion();
    }

    private void showResults() {
        body.removeAll();
        updateStats();
        String weakSubjects = quiz.getWeakSubjects();
        int remaining = quiz.getWrongCount();

        JPanel summary = stack();
        summary.add(label("SESSION COMPLETE", 13, TEAL, true));
        summary.add(Box.createVerticalStrut(10));
        summary.add(label("Your results", 26, INK, true));
        summary.add(label(quiz.getQuizScore() + " / " + quiz.getTotalQuestions(), 36, TEAL, true));
        summary.add(Box.createVerticalStrut(12));
        summary.add(label("Weakest subjects", 13, MUTED, true));
        summary.add(label(weakSubjects, 16, remaining == 0 && roundNumber == 0 ? TEAL : INK, true));
        summary.add(Box.createVerticalStrut(10));
        if (roundNumber > 0) {
            summary.add(label("Practice round " + roundNumber + ": " + (roundSize - remaining)
                    + "/" + roundSize + " corrected", 15, TEAL, true));
        }
        if (remaining == 0) {
            String message = roundNumber == 0 ? "Perfect score!" : "All mistakes corrected!";
            summary.add(label(message, 17, TEAL, true));
        } else {
            summary.add(label("Questions left to practise: " + remaining, 15, INK, true));
        }
        summary.add(label("Practice does not change your original score.", 13, MUTED, false));
        summary.add(Box.createVerticalStrut(10));
        summary.add(label(saved ? "Result saved to results.txt." : "Could not save result.",
                13, saved ? TEAL : new Color(0xB74242), false));
        body.add(summary, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 0, 10, 0));
        actions.setOpaque(false);
        if (remaining > 0) {
            JButton practice = button(roundNumber == 0 ? "Practise missed questions" : "Retry remaining (" + remaining + ")", TEAL, WHITE);
            practice.addActionListener(event -> startPractice());
            actions.add(practice);
        }
        JButton again = button("New session", BG, INK);
        again.addActionListener(event -> restartQuiz());
        actions.add(again);
        body.add(actions, BorderLayout.SOUTH);
        refresh();
    }

    private void restartQuiz() {
        if (practicing || (!quiz.isFinished() && quiz.getAnsweredQuestions() > 0)) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Restart and discard the current session?",
                    "New session", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            quiz = new Quiz();
            for (int i = 0; i < subjects.length; i++) {
                attempted[i] = 0;
                correctAnswers[i] = 0;
            }
            roundNumber = 0;
            roundSize = 0;
            practiceIndex = 0;
            practicing = false;
            saved = false;
            showQuestion();
        } catch (IOException | IllegalArgumentException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(),
                    "Could not load questions", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Visual helper methods
    private static JPanel stack() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        return panel;
    }

    private static JLabel label(String text, int size, Color color, boolean bold) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        label.setAlignmentX(LEFT_ALIGNMENT);
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, label.getFontMetrics(label.getFont()).getHeight() + 2));
        return label;
    }

    private static JButton button(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(background.equals(TEAL) ? TEAL : BORDER),
                new EmptyBorder(13, 16, 13, 16)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void refresh() {
        revalidate();
        repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                UIManager.put("Button.disabledText", MUTED);

                JFrame window = new JFrame("StudyLoop");
                window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                window.setContentPane(new StudyLoopWindow());
                window.setSize(1050, 720);
                window.setMinimumSize(new Dimension(900, 720));
                window.setLocationRelativeTo(null);
                window.setVisible(true);

            } catch (Exception error) {
                JOptionPane.showMessageDialog(null,
                        "Could not open StudyLoop: " + error.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
