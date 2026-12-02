package quiz;

import java.util.LinkedHashMap;
import java.util.Map;

public class Question {
    private final String question;
    private final String[] options; // exactly 4
    private final int answerKey;    // 1..4

    public Question(String question, String[] options, int answerKey) {
        this.question = question;
        this.options = options;
        this.answerKey = answerKey;
    }

    public String getQuestion() { return question; }
    public String getOption(int n) { return options[n - 1]; }
    public int getAnswerKey() { return answerKey; }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("question", question);
        for (int k = 0; k < 4; k++) m.put("option " + (k + 1), options[k]);
        m.put("answerkey", answerKey);
        return m;
    }

    public static Question fromMap(Map<?, ?> m) {
        String[] o = new String[4];
        for (int k = 0; k < 4; k++) o[k] = String.valueOf(m.get("option " + (k + 1)));
        int key = ((Number) m.get("answerkey")).intValue();
        return new Question(String.valueOf(m.get("question")), o, key);
    }
}
