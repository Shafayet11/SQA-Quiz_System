package quiz;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final int QUIZ_SIZE = 10;
    private static final int MAX_LOGIN_ATTEMPTS = 3;

    private final Scanner in = new Scanner(System.in);
    private final Storage storage = new Storage("users.json", "quiz.json");

    public static void main(String[] args) {
        try {
            new Main().run();
        } catch (IOException | RuntimeException e) {
            System.out.println("System:> Error: " + e.getMessage());
        }
    }

    private void run() throws IOException {
        List<User> users = storage.loadUsers();
        User user = login(users);
        if (user == null) {
            System.out.println("System:> Too many failed attempts. Goodbye!");
            return;
        }
        if (user.isAdmin()) {
            System.out.println("System:> Welcome " + user.getUsername()
                    + "! Please create new questions in the question bank.");
            adminFlow();
        } else if (user.isStudent()) {
            System.out.println("System:> Welcome " + user.getUsername()
                    + " to the quiz! We will throw you " + QUIZ_SIZE
                    + " questions. Each MCQ mark is 1 and no negative marking. Are you ready? Press 's' to start.");
            studentFlow();
        } else {
            System.out.println("System:> Unknown role '" + user.getRole() + "'.");
        }
    }

    // ---------------- login ----------------

    private User login(List<User> users) {
        for (int attempt = 1; attempt <= MAX_LOGIN_ATTEMPTS; attempt++) {
            String name = ask("System:> Enter your username", "User:> ");
            String pass = ask("System:> Enter password", "User:> ");
            for (User u : users) {
                if (u.getUsername().equals(name) && u.passwordMatches(pass)) return u;
            }
            System.out.println("System:> Invalid username or password.");
        }
        return null;
    }

    // ---------------- admin ----------------

    private void adminFlow() throws IOException {
        while (true) {
            String question = ask("System:> Input your question", "Admin:> ");
            String[] opts = new String[4];
            for (int k = 0; k < 4; k++) {
                opts[k] = ask("System: Input option " + (k + 1) + ":", "Admin: ");
            }
            int key = 0;
            while (key < 1 || key > 4) {
                String a = ask("System: What is the answer key?", "Admin: ");
                try {
                    key = Integer.parseInt(a.trim());
                } catch (NumberFormatException e) {
                    key = 0;
                }
                if (key < 1 || key > 4) System.out.println("System:> Answer key must be a number from 1 to 4.");
            }
            storage.addQuestion(new Question(question, opts, key));
            System.out.println("System:> Saved successfully! Do you want to add more questions? (press s for start and q for quit)");
            if (!askStartOrQuit()) {
                System.out.println("System:> Goodbye!");
                return;
            }
        }
    }

    // ---------------- student ----------------

    private void studentFlow() throws IOException {
        List<Question> bank = storage.loadQuestions();
        if (bank.isEmpty()) {
            System.out.println("System:> The question bank is empty. Please ask an admin to add questions.");
            return;
        }
        if (!askStartOrQuit()) {
            System.out.println("System:> Goodbye!");
            return;
        }
        while (true) {
            int score = takeQuiz(bank);
            System.out.println();
            System.out.println("System:> " + resultMessage(score));
            System.out.println();
            System.out.println("System:> Would you like to start again? press s for start or q for quit");
            if (!askStartOrQuit()) {
                System.out.println("System:> Goodbye!");
                return;
            }
        }
    }

    /** Picks up to 10 random questions (no repeats while the bank has enough), returns the score. */
    private int takeQuiz(List<Question> bank) {
        List<Question> pool = new java.util.ArrayList<>(bank);
        Collections.shuffle(pool);
        int total = Math.min(QUIZ_SIZE, pool.size());
        int score = 0;
        for (int n = 1; n <= total; n++) {
            Question q = pool.get(n - 1);
            System.out.println();
            System.out.println("[Question " + n + "] " + q.getQuestion());
            for (int k = 1; k <= 4; k++) System.out.println(k + ". " + q.getOption(k));
            String a = ask("", "Student:> ");
            try {
                if (Integer.parseInt(a.trim()) == q.getAnswerKey()) score++;
            } catch (NumberFormatException ignored) {
                // invalid input counts as 0 mark
            }
        }
        return score;
    }

    static String resultMessage(int marks) {
        String tail = " You have got " + marks + " out of " + QUIZ_SIZE;
        if (marks >= 8) return "Excellent!" + tail;
        if (marks >= 5) return "Good." + tail;
        if (marks >= 2) return "Very poor!" + tail;
        return "Very sorry you are failed." + tail;
    }

    // ---------------- helpers ----------------

    private String ask(String prompt, String inputLabel) {
        if (!prompt.isEmpty()) System.out.println(prompt);
        System.out.print(inputLabel);
        if (!in.hasNextLine()) throw new IllegalStateException("No more input.");
        return in.nextLine().trim();
    }

    /** @return true for 's', false for 'q'. Re-asks on anything else. */
    private boolean askStartOrQuit() {
        while (true) {
            String a = ask("", "User:> ");
            if (a.equalsIgnoreCase("s")) return true;
            if (a.equalsIgnoreCase("q")) return false;
            System.out.println("System:> Please press 's' for start or 'q' for quit.");
        }
    }
}
