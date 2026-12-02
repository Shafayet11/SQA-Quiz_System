package quiz;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Reads/writes users.json and quiz.json. */
public class Storage {
    private final Path usersFile;
    private final Path quizFile;

    public Storage(String usersPath, String quizPath) {
        this.usersFile = Paths.get(usersPath);
        this.quizFile = Paths.get(quizPath);
    }

    public List<User> loadUsers() throws IOException {
        List<User> users = new ArrayList<>();
        for (Object o : (List<?>) Json.parse(read(usersFile))) {
            Map<?, ?> m = (Map<?, ?>) o;
            users.add(new User(String.valueOf(m.get("username")),
                    String.valueOf(m.get("password")),
                    String.valueOf(m.get("role"))));
        }
        return users;
    }

    public List<Question> loadQuestions() throws IOException {
        List<Question> list = new ArrayList<>();
        if (!Files.exists(quizFile)) return list;
        String text = read(quizFile).trim();
        if (text.isEmpty()) return list;
        for (Object o : (List<?>) Json.parse(text)) list.add(Question.fromMap((Map<?, ?>) o));
        return list;
    }

    public void saveQuestions(List<Question> questions) throws IOException {
        List<Object> out = new ArrayList<>();
        for (Question q : questions) out.add(q.toMap());
        Files.write(quizFile, (Json.write(out) + "\n").getBytes(StandardCharsets.UTF_8));
    }

    /** Appends one question to quiz.json. */
    public void addQuestion(Question q) throws IOException {
        List<Question> all = loadQuestions();
        all.add(q);
        saveQuestions(all);
    }

    private static String read(Path p) throws IOException {
        return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
    }
}
