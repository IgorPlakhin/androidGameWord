package com.plakhin.proj15;

import static com.plakhin.proj15.MainActivity.savedGame;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.plakhin.proj15.dao.AppDatabase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class QuizActivity extends AppCompatActivity {

    private static final int WORDS_PER_ROW = 3;
    private static final long BLITZ_MS   = 2 * 60 * 1000L;  // 2 минуты
    private static final long SHORT_MS   = 5 * 60 * 1000L;  // пятиминутка
    private static final long LONG_MS    = 45 * 60 * 1000L; // академический час

    private String difficulty;
    private String category;
    private String mode = "long"; // blitz / short / long

    private List<Question> questions = new ArrayList<>();
    private int currentIndex = 0;
    private int correctCount = 0;
    private int score1 = 0, score2 = 0;

    private boolean isTwoPlayers = false;
    private boolean gameOver = false;
    private boolean answered = false;

    private String player1, player2;

    private String phrase = null;
    private List<String> shuffledWords = new ArrayList<>();
    private List<Integer> answerIndices = new ArrayList<>();
    private List<Button> wordButtons = new ArrayList<>();

    private LinearLayout answerRow, wordsRow;
    private TextView quizHeader, timerText;
    private Button btnCheck, btnNext;
    private CountDownTimer timer;

    // ---- сохранённая партия (для кнопки «Продолжить» в MainActivity) ----
    private static boolean unfinished = false;
    private static boolean savedIsTwo;
    private static String savedDifficulty, savedCategory, savedMode, savedP1, savedP2;
    private static int savedIndex, savedCorrect, savedScore1, savedScore2;

    public static boolean hasUnfinishedGame() { return unfinished; }
    public static boolean isSavedTwoPlayers() { return savedIsTwo; }
    public static String  getSavedDifficulty(){ return savedDifficulty; }
    public static String  getSavedCategory()  { return savedCategory; }
    public static String  getSavedMode()      { return savedMode; }
    public static String  getSavedP1()        { return savedP1; }
    public static String  getSavedP2()        { return savedP2; }
    public static int     getSavedIndex()     { return savedIndex; }
    public static int     getSavedCorrect()   { return savedCorrect; }
    public static int     getSavedScore1()    { return savedScore1; }
    public static int     getSavedScore2()    { return savedScore2; }
    public static void    clearUnfinished()   { unfinished = false; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        player1 = getIntent().getStringExtra("player1");
        player2 = getIntent().getStringExtra("player2");
        isTwoPlayers = player1 != null && player2 != null;

        difficulty = getIntent().getStringExtra("difficulty");
        category = getIntent().getStringExtra("category");
        mode = getIntent().getStringExtra("mode");
        if (mode == null) mode = "long";

        timerText = findViewById(R.id.timerText);
        quizHeader = findViewById(R.id.quizHeader);
        answerRow = findViewById(R.id.answerRow);
        wordsRow = findViewById(R.id.wordsRow);
        btnCheck = findViewById(R.id.btnCheck);
        btnNext = findViewById(R.id.btnNext);

        long duration;
        switch (mode) {
            case "blitz": duration = BLITZ_MS; break;
            case "short": duration = SHORT_MS; break;
            default:      duration = LONG_MS;  break;
        }
        startTimer(duration);

        quizHeader.setText("Тема: " + category + " · Сложность: " + difficulty);

        btnCheck.setOnClickListener(v -> checkAnswer());
        btnNext.setOnClickListener(v -> nextQuestion());

        loadQuestions();
    }

    private String currentPlayer() {
        if (!isTwoPlayers) return null;
        return (currentIndex % 2 == 0) ? player1 : player2;
    }

    private void loadQuestions() {
        AppDatabase db = AppDatabase.getDatabase(this);
        Executors.newSingleThreadExecutor().execute(() -> {
            // если в базе не полный набор — пересобираем с нуля
            if (db.questionDao().getCount() < 40) {
                db.questionDao().clearAll();
                db.questionDao().insert(
                        new Question("easy", "classic", "to be or not to be"),
                        new Question("easy", "classic", "The truth is rarely pure and never simple"),
                        new Question("easy", "classic", "The Fellowship of the Ring"),
                        new Question("easy", "classic", "Big Brother is watching you"),
                        new Question("easy", "classic", "Cry ‘Havoc!’, and let slip the dogs of war"),

                        new Question("average", "classic", "All animals are equal, but some animals are more equal than others"),
                        new Question("average", "classic", "I wish it need not have happened in my time"),
                        new Question("average", "classic", "It was the best of times, it was the worst of times"),
                        new Question("average", "classic", "Life is far too important a thing ever to talk seriously about"),
                        new Question("average", "classic", "All the world’s a stage"),

                        new Question("hard", "classic", "We know what we are, but not what we may be"),
                        new Question("hard", "classic", "Pride will have no other way, but to sink in its own pride"),
                        new Question("hard", "classic", "You like every one; that is to say, you are indifferent to everyone"),
                        new Question("hard", "classic", "Experience is merely the name men gave to their mistakes"),

                        new Question("easy", "HPotter", "I solemnly swear that I am up to no good"),
                        new Question("easy", "HPotter", "It's not Hogwarts without you, Hagrid"),
                        new Question("easy", "HPotter", "I'm not going to be murdered"),
                        new Question("average", "HPotter", "Oh, I wonder what it would be like to have a difficult life?"),
                        new Question("average", "HPotter", "We've got one thing that Voldemort doesn't have: something worth fighting for"),
                        new Question("hard", "HPotter", "Expecto Patronum"),
                        new Question("hard", "HPotter", "Working hard is important, but there's something that matters even more: believing in yourself"),
                        new Question("hard", "HPotter", "You're the weak one. And you'll never know love or friendship. And I feel sorry for you"),

                        new Question("easy", "cinema", "Back to the future"),
                        new Question("easy", "cinema", "I'll be back"),
                        new Question("easy", "cinema", "May the Force be with you"),
                        new Question("average", "cinema", "Houston, we have a problem"),
                        new Question("hard", "cinema", "Frankly, my dear, I don't give a damn"),

                        new Question("easy", "life_situate", "This is my playroom"),
                        new Question("easy", "life_situate", "She's in the bathroom"),
                        new Question("easy", "life_situate", "Is she in the kitchen?"),
                        new Question("easy", "life_situate", "How old are you?"),
                        new Question("easy", "life_situate", "I don't like chips"),
                        new Question("easy", "life_situate", "My favourite food is pizza"),
                        new Question("easy", "life_situate", "He can swim like a fish"),
                        new Question("easy", "life_situate", "The children are standing in the garden"),
                        new Question("easy", "life_situate", "Who is eating an apple?"),
                        new Question("easy", "life_situate", "What are the boys doing?"),
                        new Question("easy", "life_situate", "Can you run like a horse?"),
                        new Question("easy", "life_situate", "She's got fair hair"),
                        new Question("easy", "life_situate", "We are flying a kite at the moment"),
                        new Question("easy", "life_situate", "Does your sister read books every day?")
                );
            }

            int count = db.questionDao().getCount();
            Log.d("QuizDB", "Вопросов в базе после сида: " + count);

            List<Question> list = db.questionDao().getQuestions(difficulty, category);
            Log.d("QuizDB", "Выбрано difficulty=" + difficulty
                    + ", category=" + category + ", найдено: "
                    + (list == null ? "null" : list.size()));

            if (list != null && list.size() > 1) {
                Collections.shuffle(list);
            }

            List<Question> finalList = list;
            runOnUiThread(() -> {
                if (finalList == null || finalList.isEmpty()) {
                    Toast.makeText(this, "Нет вопросов для этой темы", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                questions = finalList;
                currentIndex = 0;
                correctCount = 0;
                score1 = 0;
                score2 = 0;

                boolean resume = getIntent().getBooleanExtra("resume", false);
                if (resume) {
                    ArrayList<String> phrases = getIntent().getStringArrayListExtra("phrases");
                    if (phrases != null && !phrases.isEmpty()) {
                        List<Question> restored = new ArrayList<>();
                        for (String p : phrases) {
                            for (Question q : finalList) {
                                if (q.phrase.equals(p)) { restored.add(q); break; }
                            }
                        }
                        if (!restored.isEmpty()) {
                            questions = restored;
                            currentIndex = getIntent().getIntExtra("resumeIndex", 0);
                            if (currentIndex < 0 || currentIndex >= questions.size()) {
                                currentIndex = 0;
                            }
                            score1 = getIntent().getIntExtra("score1", 0);
                            score2 = getIntent().getIntExtra("score2", 0);
                            correctCount = getIntent().getIntExtra("correct", 0);
                        }
                    }
                }

                // для двух игроков нужна чётная длина (поровну на каждого)
                if (isTwoPlayers && questions.size() > 1 && questions.size() % 2 == 1) {
                    questions.remove(questions.size() - 1);
                }

                showQuestion(questions.get(currentIndex).phrase);
            });
        });
    }


    private void showQuestion(String newPhrase) {
        saveStaticProgress();

        phrase = newPhrase;
        answerIndices.clear();
        answered = false;

        btnCheck.setEnabled(true);
        btnNext.setEnabled(false);
        btnNext.setText("Следующий вопрос");

        String turn = isTwoPlayers ? " · Ход: " + currentPlayer() : "";
        quizHeader.setText("Тема: " + category + " · Сложность: " + difficulty
                + " · Вопрос " + (currentIndex + 1) + " из " + questions.size() + turn);

        List<String> words = new ArrayList<>();
        for (String w : phrase.trim().split("\\s+")) {
            if (!w.isEmpty()) words.add(w);
        }

        List<String> shuffled = new ArrayList<>(words);
        if (words.size() > 1) {
            do {
                Collections.shuffle(shuffled);
            } while (shuffled.equals(words));
        }

        shuffledWords = shuffled;
        wordButtons.clear();

        answerRow.removeAllViews();
        wordsRow.removeAllViews();

        LinearLayout currentRow = null;
        for (int i = 0; i < shuffled.size(); i++) {
            if (i % WORDS_PER_ROW == 0) {
                currentRow = new LinearLayout(this);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                wordsRow.addView(currentRow);
            }
            final int index = i;
            Button b = makeWordButton(shuffled.get(i));
            b.setOnClickListener(v -> {
                if (answered) return;
                if (b.isEnabled()) {
                    answerIndices.add(index);
                    renderAnswer();
                    b.setEnabled(false);
                    b.setAlpha(0.3f);
                }
            });
            wordButtons.add(b);
            currentRow.addView(b);
        }
        renderAnswer();
    }

    private Button makeWordButton(String word) {
        Button b = new Button(this);
        b.setText(word);
        b.setAllCaps(false);
        b.setTextSize(14f);
        b.setBackgroundTintList(
                ContextCompat.getColorStateList(this, R.color.purple));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(4, 4, 4, 4);
        b.setLayoutParams(lp);
        return b;
    }

    private void renderAnswer() {
        answerRow.removeAllViews();
        LinearLayout currentRow = null;
        for (int i = 0; i < answerIndices.size(); i++) {
            if (i % WORDS_PER_ROW == 0) {
                currentRow = new LinearLayout(this);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                answerRow.addView(currentRow);
            }
            final int pos = i;
            int wordIndex = answerIndices.get(i);
            Button b = makeWordButton(shuffledWords.get(wordIndex));
            b.setOnClickListener(v -> {
                if (answered) return;
                answerIndices.remove(pos);
                renderAnswer();
                Button source = wordButtons.get(wordIndex);
                source.setEnabled(true);
                source.setAlpha(1f);
            });
            currentRow.addView(b);
        }
    }

    private void checkAnswer() {
        if (answered) return;
        if (answerIndices.isEmpty()) {
            Toast.makeText(this, "Соберите фразу из слов ниже", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < answerIndices.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(shuffledWords.get(answerIndices.get(i)));
        }

        boolean correct = sb.toString().equalsIgnoreCase(phrase);

        if (correct) {
            correctCount++;
            if (isTwoPlayers) {
                if (currentIndex % 2 == 0) score1++;
                else score2++;
            }
        }

        if (correct) {
            Toast.makeText(this, "Верно!", Toast.LENGTH_SHORT).show();
            if ("blitz".equals(mode)) {
                nextQuestion(); // в блице — сразу следующая фраза
                return;
            }
        } else {
            Toast.makeText(this, "Не совпало. Правильно: " + phrase,
                    Toast.LENGTH_LONG).show();
        }

        answered = true;
        btnCheck.setEnabled(false);
        btnNext.setEnabled(true);
        btnNext.setText(currentIndex + 1 < questions.size()
                ? "Следующий вопрос" : "Показать результаты");
    }

    private void nextQuestion() {
        currentIndex++;
        if (currentIndex < questions.size()) {
            showQuestion(questions.get(currentIndex).phrase);
        } else {
            showResults();
        }
    }

    private void startTimer(long durationMs) {
        timer = new CountDownTimer(durationMs, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long minutes = millisUntilFinished / 60000;
                long seconds = (millisUntilFinished / 1000) % 60;
                timerText.setText(String.format(Locale.getDefault(),
                        "%d:%02d", minutes, seconds));
            }

            @Override
            public void onFinish() {
                timerText.setText("0:00");
                finishGame();
            }
        }.start();
    }

    private void cancelTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private String buildResultMessage(boolean timeOut) {

        String suffix = timeOut ? " <small>[время вышло]</small>" : "";
        StringBuilder sb = new StringBuilder();
        if (isTwoPlayers) {
            String verdict;
            int color;
            if (score1 > score2)      { verdict = player1 + " выиграл!"; color = 0xFF2E7D32; }
            else if (score2 > score1) { verdict = player2 + " выиграл!"; color = 0xFF2E7D32; }
            else                      { verdict = "Ничья!";              color = 0xFF8B5A2B; }

            sb.append("<big><b>Двое · ").append(escape(category))
                    .append(" · ").append(escape(difficulty))
                    .append(" · ").append(escape(mode)).append("</b></big>").append(suffix).append("<br><br>")
                    .append("<font color='#8B5A2B'><b>")
                    .append(escape(player1)).append(": ").append(score1)
                    .append("  |  ").append(escape(player2)).append(": ").append(score2)
                    .append("</b></font><br><br>")
                    .append("<big><font color='#B8860B'><b>").append(verdict).append("</b></font></big>");
        } else {
            sb.append("<big><b>Один · ").append(escape(category))
                    .append(" · ").append(escape(difficulty))
                    .append(" · ").append(escape(mode)).append("</b></big>").append(suffix).append("<br><br>")
                    .append("<big>Правильных: <b>").append(correctCount)
                    .append("</b> из ").append(questions.size()).append("</big>");
        }
        return String.valueOf(Html.fromHtml(sb.toString(), Html.FROM_HTML_MODE_LEGACY));



    }

    private String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
    private void showResults() {
        if (gameOver) return;
        cancelTimer();
        gameOver = true;
        MainActivity.savedGame = null;

        saveStaticProgress();
        String message = buildResultMessage(false);
        saveResult(message);

        new AlertDialog.Builder(this)
                .setTitle("Результаты")
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("В меню", (dialog, which) -> finish())
                .setNegativeButton("Пройти ещё раз", (dialog, which) -> {
                    gameOver = false;
                    currentIndex = 0;
                    correctCount = 0;
                    score1 = 0;
                    score2 = 0;
                    Collections.shuffle(questions);
                    showQuestion(questions.get(currentIndex).phrase);
                })
                .show();
    }

    private void finishGame() {
        if (gameOver) return;
        cancelTimer();
        gameOver = true;
        MainActivity.savedGame = null;

        saveStaticProgress();
        String message = buildResultMessage(true);
        saveResult(message);

        new AlertDialog.Builder(this)
                .setTitle("Время вышло!")
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("OK", (d, w) -> finish())
                .show();
    }

    private void saveResult(String message) {
        List<String> history = MainActivity.getGameHistory();
        history.add(message);
        if (history.size() > 10) {
            history.remove(0);
        }
    }

    // ---- сохранение прогресса ----

    private void saveStaticProgress() {
        savedIsTwo = isTwoPlayers;
        savedDifficulty = difficulty;
        savedCategory = category;
        savedMode = mode;
        savedP1 = player1;
        savedP2 = player2;
        savedIndex = currentIndex;
        savedCorrect = correctCount;
        savedScore1 = score1;
        savedScore2 = score2;
    }

    private void saveProgress() {
        MainActivity.SavedGame sg = new MainActivity.SavedGame();
        sg.difficulty = difficulty;
        sg.category = category;
        sg.mode = mode;
        sg.player1 = player1;
        sg.player2 = player2;
        sg.index = currentIndex;
        sg.score1 = score1;
        sg.score2 = score2;
        for (Question q : questions) {
            sg.phrases.add(q.phrase);
        }
        MainActivity.savedGame = sg;
        unfinished = true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (!gameOver) {
            cancelTimer();
            saveProgress();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // после возврата на экран таймер перезапускается заново
        if (!gameOver && timer == null) {
            long duration;
            switch (mode) {
                case "blitz": duration = BLITZ_MS; break;
                case "short": duration = SHORT_MS; break;
                default:      duration = LONG_MS;  break;
            }
            startTimer(duration);
        }
    }

    @Override
    public void onBackPressed() {
        // прогресс уже сохранён в onPause — просто выходим в меню
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelTimer();
    }

    /** Запуск сохранённой партии из MainActivity. */
    public static void resumeGame(Context ctx) {
        MainActivity.SavedGame s = savedGame;
        if (s == null) return;

        Intent intent = new Intent(ctx, QuizActivity.class);
        intent.putExtra("difficulty", s.difficulty);
        intent.putExtra("category", s.category);
        intent.putExtra("mode", s.mode);
        intent.putExtra("player1", s.player1);
        intent.putExtra("player2", s.player2);
        intent.putExtra("resume", true);
        intent.putExtra("resumeIndex", s.index);
        intent.putExtra("score1", s.score1);
        intent.putExtra("score2", s.score2);
        intent.putExtra("correct", getSavedCorrect());
        intent.putStringArrayListExtra("phrases", s.phrases);

        ctx.startActivity(intent);
    }
}
