package com.plakhin.proj15;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TabHost;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.plakhin.proj15.dao.AppDatabase;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;


public class MainActivity extends AppCompatActivity {

    private String selectedDifficulty = null;
    private String selectedCategory = null;
    private String selectedMode = null; // "blitz", "short", "long"
    private Button btnEasy, btnMedium, btnHard;
    private Button btnClassic, btnPotter, btnLife, btnCinema;
    private String player1Name="Player1";
    private String player2Name="Player2";
    private static final List<String> gameHistory = new ArrayList<>();
    private TextView ratingText;
    private Button mpBlitz, mpShort, mpLong;
    private Button mpEasy, mpMedium, mpHard;
    private Button mpClassic, mpPotter, mpLife, mpCinema;
    private LinearLayout mpCategoryBlock, mpModeBlock;
    private LinearLayout mpDifficultBlock;
    private LinearLayout oneplayercategoryBlock, oneplayermodeBlock;
    private Button btnMpNext;


    private LinearLayout mpNameBlock;
    private LinearLayout categoryBlock, modeBlock;
    private LinearLayout difficultyBlock;
    private LinearLayout resumeBlock;
    private LinearLayout btnNewGame;
    private boolean gameFinished = false; // ставьте true в showResults() и finishGame()
    private static String currentUserLogin = "guest";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        // Логин берём один раз — из интента, которым нас запустили
        String login = getIntent().getStringExtra("USER_LOGIN");
        setCurrentUserLogin(login);

        TextView tvGreeting = findViewById(R.id.greetingText);
        tvGreeting.setText("Hello, " + currentUserLogin);

        TabHost tabHost = findViewById(android.R.id.tabhost);
        tabHost.setup();
        tabHost.addTab(tabHost.newTabSpec("tab1").setIndicator("One player").setContent(R.id.tab1));
        tabHost.addTab(tabHost.newTabSpec("tab2").setIndicator("Two players").setContent(R.id.tab2));
        tabHost.addTab(tabHost.newTabSpec("tab3").setIndicator("Rating").setContent(R.id.tab3));

        // ===== 1. ВСЕ findViewById =====
        btnEasy   = findViewById(R.id.difficult_easy);
        btnMedium = findViewById(R.id.difficult_medium);
        btnHard   = findViewById(R.id.difficult_hard);
        btnClassic = findViewById(R.id.theme_classic);
        btnPotter  = findViewById(R.id.theme_Potter);
        btnLife    = findViewById(R.id.Life);
        btnCinema  = findViewById(R.id.Cinema);
        resumeBlock = findViewById(R.id.resumeBlock);

        categoryBlock   = findViewById(R.id.categoryBlock);
        modeBlock       = findViewById(R.id.modeBlock);
        difficultyBlock = findViewById(R.id.difficultyBlock);

        mpEasy   = findViewById(R.id.mp_easy);
        mpMedium = findViewById(R.id.mp_medium);
        mpHard   = findViewById(R.id.mp_hard);
        mpClassic = findViewById(R.id.mp_theme_classic);
        mpPotter  = findViewById(R.id.mp_theme_Potter);
        mpLife    = findViewById(R.id.mp_Life);
        mpCinema  = findViewById(R.id.mp_Cinema);
        mpBlitz = findViewById(R.id.mp_blitz);
        mpShort = findViewById(R.id.mp_short);
        mpLong  = findViewById(R.id.mp_long);

        mpDifficultBlock = findViewById(R.id.mpDifficultBlock);
        mpCategoryBlock  = findViewById(R.id.mpCategoryBlock);
        mpModeBlock      = findViewById(R.id.mpModeBlock);
        mpNameBlock      = findViewById(R.id.mpnameplayerBlock);

        btnMpNext = findViewById(R.id.btnMpNext);
        btnMpNext.setVisibility(View.GONE);

        ratingText = findViewById(R.id.ratingText);

        // ===== 2. ВСЕ слушатели =====
        btnEasy.setOnClickListener(v -> selectDifficulty("easy"));
        btnMedium.setOnClickListener(v -> selectDifficulty("average"));
        btnHard.setOnClickListener(v -> selectDifficulty("hard"));

        btnClassic.setOnClickListener(v -> selectCategory("classic", btnClassic));
        btnPotter.setOnClickListener(v -> selectCategory("HPotter", btnPotter));
        btnLife.setOnClickListener(v -> selectCategory("life_situate", btnLife));
        btnCinema.setOnClickListener(v -> selectCategory("cinema", btnCinema));

        findViewById(R.id.blitz).setOnClickListener(v -> selectMode("blitz"));
        findViewById(R.id.short_mode).setOnClickListener(v -> selectMode("short"));
        findViewById(R.id.long_mode).setOnClickListener(v -> selectMode("long"));

        findViewById(R.id.btnRefreshRating).setOnClickListener(v -> updateRatingView());
        findViewById(R.id.btnStartMultiplayer).setOnClickListener(v -> startMultiplayerGame());
        findViewById(R.id.btnNewGame).setOnClickListener(v -> {
            MainActivity.savedGame = null;
            resumeBlock.setVisibility(LinearLayout.GONE);
            Toast.makeText(this, "Партия сброшена, начните заново", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btnMpNext).setOnClickListener(v -> confirmNames());

        mpEasy.setOnClickListener(v -> selectMpDifficulty("easy"));
        mpMedium.setOnClickListener(v -> selectMpDifficulty("average"));
        mpHard.setOnClickListener(v -> selectMpDifficulty("hard"));

        mpClassic.setOnClickListener(v -> selectMpCategory("classic"));
        mpPotter.setOnClickListener(v -> selectMpCategory("HPotter"));
        mpLife.setOnClickListener(v -> selectMpCategory("life_situate"));
        mpCinema.setOnClickListener(v -> selectMpCategory("cinema"));

        mpBlitz.setOnClickListener(v -> selectMultiplayerMode("blitz"));
        mpShort.setOnClickListener(v -> selectMultiplayerMode("short"));
        mpLong.setOnClickListener(v -> selectMultiplayerMode("long"));

        btnMpNext.setOnClickListener(v -> {
            selectedDifficulty = null;
            selectedCategory = null;
            selectedMode = null;
            mpDifficultBlock.setVisibility(LinearLayout.VISIBLE);
            mpCategoryBlock.setVisibility(LinearLayout.GONE);
            mpModeBlock.setVisibility(LinearLayout.GONE);
            btnMpNext.setVisibility(View.GONE);
        });

        // стартовое состояние мастера
        mpCategoryBlock.setVisibility(LinearLayout.GONE);
        mpModeBlock.setVisibility(LinearLayout.GONE);
        mpDifficultBlock.setVisibility(LinearLayout.VISIBLE);
        difficultyBlock.setVisibility(LinearLayout.VISIBLE);
        categoryBlock.setVisibility(LinearLayout.GONE);
        modeBlock.setVisibility(LinearLayout.GONE);

        seedQuestions();
    }

    public static void setCurrentUserLogin(String login) {
        currentUserLogin = (login != null && !login.isEmpty()) ? login : "guest";
    }

    public static String getCurrentUserLogin() {
        return currentUserLogin;
    }

    private void selectDifficulty(String difficulty) {
        selectedDifficulty = difficulty;
        btnEasy.setAlpha(1f); btnMedium.setAlpha(1f); btnHard.setAlpha(1f);
        switch (difficulty) {
            case "easy":    btnEasy.setAlpha(0.5f);   break;
            case "average": btnMedium.setAlpha(0.5f); break;
            case "hard":    btnHard.setAlpha(0.5f);   break;
        }

        difficultyBlock.setVisibility(LinearLayout.GONE);
        categoryBlock.setVisibility(LinearLayout.VISIBLE);
        selectedCategory = null;
    }

    private void selectCategory(String category, Button selected) {
        selectedCategory = category;
        btnClassic.setAlpha(1f); btnPotter.setAlpha(1f);
        btnLife.setAlpha(1f);    btnCinema.setAlpha(1f);
        selected.setAlpha(0.5f);

        categoryBlock.setVisibility(LinearLayout.GONE);
        modeBlock.setVisibility(LinearLayout.VISIBLE);
        selectedMode = null;
    }

    private void selectMode(String mode) {
        selectedMode = mode;
        ((Button) findViewById(R.id.blitz)).setAlpha(1f);
        ((Button) findViewById(R.id.short_mode)).setAlpha(1f);
        ((Button) findViewById(R.id.long_mode)).setAlpha(1f);
        if ("blitz".equals(mode))      findViewById(R.id.blitz).setAlpha(0.5f);
        else if ("short".equals(mode)) findViewById(R.id.short_mode).setAlpha(0.5f);
        else                           findViewById(R.id.long_mode).setAlpha(0.5f);

        modeBlock.setVisibility(LinearLayout.GONE);
        startGame();
    }

    public static List<String> getGameHistory() {
        return gameHistory;
    }

    private void startGame() {
        if (selectedDifficulty == null || selectedCategory == null || selectedMode == null) {
            Toast.makeText(this, "Сначала выбери сложность, тему и режим",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra("difficulty", selectedDifficulty);
        intent.putExtra("category", selectedCategory);
        intent.putExtra("mode", selectedMode);
        intent.putExtra("user_login", currentUserLogin); // передаём игрока в игру

        startActivity(intent);




    }

    private void seedQuestions() {
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(this);
            if (db.questionDao().getCount() == 0) {
                db.questionDao().insert(
                        new Question("easy", "classic", "to be or not to be"),
                        new Question("easy", "HPotter", "I solemnly swear that I am up to no good"),
                        new Question("easy", "cinema", "Back to the future"),
                        new Question("average", "classic", "All the world’s a stage"),
                        new Question("hard", "HPotter", "Expecto Patronum")
                );
            }
        });
    }
    private void startMultiplayerGame() {
        if (selectedDifficulty == null || selectedCategory == null || selectedMode == null) {
            Toast.makeText(this, "Сначала выбери сложность, тему и режим", Toast.LENGTH_SHORT).show();
            return;
        }

        // СКРЫВАЕМ ВСЕ ПАНЕЛИ ВЫБОРА В MULTIPLAYER
        mpDifficultBlock.setVisibility(View.GONE);    // сложность
        mpCategoryBlock.setVisibility(View.GONE);     // категории
        mpModeBlock.setVisibility(View.GONE);         // режимы

        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra("difficulty", selectedDifficulty);
        intent.putExtra("category", selectedCategory);
        intent.putExtra("mode", selectedMode);
        intent.putExtra("isTwoPlayers", true);
        intent.putExtra("player1", player1Name);
        intent.putExtra("player2", player2Name);

        startActivity(intent);
    }


    private void updateRatingView() {
        if (gameHistory.isEmpty()) {
            ratingText.setText("Пока нет сыгранных партий.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < gameHistory.size(); i++) {
            sb.append((i + 1)).append(". ").append(gameHistory.get(i)).append("\n");
        }
        ratingText.setText(sb.toString());
    }

    private void selectMultiplayerMode(String mode) {
        selectedMode = mode;
        mpBlitz.setAlpha(1f); mpShort.setAlpha(1f); mpLong.setAlpha(1f);
        if ("blitz".equals(mode)) mpBlitz.setAlpha(0.5f);
        else if ("short".equals(mode)) mpShort.setAlpha(0.5f);
        else mpLong.setAlpha(0.5f);

        mpDifficultBlock.setVisibility(LinearLayout.GONE);
        mpCategoryBlock.setVisibility(LinearLayout.GONE);
        mpModeBlock.setVisibility(LinearLayout.GONE);

        findViewById(R.id.btnStartMultiplayer).setVisibility(LinearLayout.VISIBLE);
    }



    private void selectMpDifficulty(String difficulty) {
        selectedDifficulty = difficulty;
        mpEasy.setAlpha(1f); mpMedium.setAlpha(1f); mpHard.setAlpha(1f);
        if ("easy".equals(difficulty)) mpEasy.setAlpha(0.5f);
        else if ("average".equals(difficulty)) mpMedium.setAlpha(0.5f);
        else mpHard.setAlpha(0.5f);

        mpDifficultBlock.setVisibility(LinearLayout.GONE);
        mpCategoryBlock.setVisibility(LinearLayout.VISIBLE);
        selectedCategory = null;
    }

    private void selectMpCategory(String category) {
        selectedCategory = category;
        mpClassic.setAlpha(1f); mpPotter.setAlpha(1f);
        mpLife.setAlpha(1f);    mpCinema.setAlpha(1f);
        switch (category) {
            case "classic":      mpClassic.setAlpha(0.5f); break;
            case "HPotter":      mpPotter.setAlpha(0.5f);  break;
            case "life_situate": mpLife.setAlpha(0.5f);    break;
            default:             mpCinema.setAlpha(0.5f);  break;
        }

        mpCategoryBlock.setVisibility(LinearLayout.GONE);
        mpModeBlock.setVisibility(LinearLayout.VISIBLE);
        selectedMode = null;
    }


    @Override
   protected void onResume() {
       super.onResume();
       updateRatingView();
       difficultyBlock.setVisibility(LinearLayout.VISIBLE);
       categoryBlock.setVisibility(LinearLayout.GONE);
       modeBlock.setVisibility(LinearLayout.GONE);

       mpDifficultBlock.setVisibility(LinearLayout.VISIBLE);
       mpCategoryBlock.setVisibility(LinearLayout.GONE);
       mpModeBlock.setVisibility(LinearLayout.GONE);
//       mpPlayersBlock.setVisibility(LinearLayout.GONE);
   }

    private void confirmPlayerNames() {
        EditText et1 = findViewById(R.id.player1Name);
        EditText et2 = findViewById(R.id.player2Name);

        String name1 = et1.getText().toString().trim();
        String name2 = et2.getText().toString().trim();

        if (name1.isEmpty() || name2.isEmpty()) {
            Toast.makeText(this, "Оба игрока должны ввести имя", Toast.LENGTH_SHORT).show();
            return;
        }

        // прячем имена, открываем сложность
        mpNameBlock.setVisibility(LinearLayout.GONE);
        mpDifficultBlock.setVisibility(LinearLayout.VISIBLE);
    }

    private void hideContinueButton() {
        if (btnMpNext != null) {
            btnMpNext.setVisibility(View.GONE);
        }
    }
    private void confirmNames() {
        EditText et1 = findViewById(R.id.player1Name);
        EditText et2 = findViewById(R.id.player2Name);

        String name1 = et1.getText().toString().trim();
        String name2 = et2.getText().toString().trim();

        if (name1.isEmpty() || name2.isEmpty()) {
            Toast.makeText(this, "Оба игрока должны ввести имя", Toast.LENGTH_SHORT).show();
            return;
        }
        if (name1.equalsIgnoreCase(name2)) {
            Toast.makeText(this, "Имена игроков должны различаться", Toast.LENGTH_SHORT).show();
            return;
        }

        // скрываем первый шаг
        mpNameBlock.setVisibility(LinearLayout.GONE);

        // открываем второй — сложность
        mpDifficultBlock.setVisibility(LinearLayout.VISIBLE);
    }

    private void resetMenu() {
        // Сбрасываем выбор
        selectedDifficulty = null;
        selectedCategory = null;
        selectedMode = null;

        // Возвращаем прозрачность кнопок к 1.0
        if (btnEasy != null) btnEasy.setAlpha(1f);
        if (btnMedium != null) btnMedium.setAlpha(1f);
        if (btnHard != null) btnHard.setAlpha(1f);

        if (btnClassic != null) btnClassic.setAlpha(1f);
        if (btnPotter != null) btnPotter.setAlpha(1f);
        if (btnLife != null) btnLife.setAlpha(1f);
        if (btnCinema != null) btnCinema.setAlpha(1f);

        // Показываем нужные блоки для вкладки One Player
        if (categoryBlock != null) categoryBlock.setVisibility(LinearLayout.GONE); // сначала скрываем
        if (modeBlock != null) modeBlock.setVisibility(LinearLayout.GONE);

        // Логика открытия блоков зависит от текущего таба.
        // Самый простой вариант: показать блок сложности, остальные скрыть.
        if (categoryBlock != null) categoryBlock.setVisibility(LinearLayout.GONE);
        if (modeBlock != null) modeBlock.setVisibility(LinearLayout.GONE);

        // Для мультиплеера (tab2) тоже нужно сбросить видимость mp-блоков
        if (mpCategoryBlock != null) mpCategoryBlock.setVisibility(LinearLayout.GONE);
        if (mpModeBlock != null) mpModeBlock.setVisibility(LinearLayout.GONE);
        if (mpDifficultBlock != null) mpDifficultBlock.setVisibility(LinearLayout.VISIBLE); // сложность всегда видна первой
        if (difficultyBlock != null) difficultyBlock.setVisibility(LinearLayout.VISIBLE);

    }
    public static class SavedGame {
        public String difficulty, category, mode, player1, player2;
        public int index, score1, score2;
        public ArrayList<String> phrases = new ArrayList<>(); // порядок вопросов
    }

    public static SavedGame savedGame = null;


    private void resetUI() {
        selectedDifficulty = null;
        selectedCategory = null;
        selectedMode = null;

        // Возвращаем прозрачность кнопок
        btnEasy.setAlpha(1f);
        btnMedium.setAlpha(1f);
        btnHard.setAlpha(1f);
        btnClassic.setAlpha(1f);
        btnPotter.setAlpha(1f);
        btnLife.setAlpha(1f);
        btnCinema.setAlpha(1f);

        mpEasy.setAlpha(1f);
        mpMedium.setAlpha(1f);
        mpHard.setAlpha(1f);
        mpClassic.setAlpha(1f);
        mpPotter.setAlpha(1f);
        mpLife.setAlpha(1f);
        mpCinema.setAlpha(1f);
        mpBlitz.setAlpha(1f);
        mpShort.setAlpha(1f);
        mpLong.setAlpha(1f);

        // Соло: снова показываем блок сложности, прячем остальное
        if (difficultyBlock != null) difficultyBlock.setVisibility(LinearLayout.VISIBLE);
        categoryBlock.setVisibility(LinearLayout.GONE);
        modeBlock.setVisibility(LinearLayout.GONE);

        // Мультиплеер: показываем блок сложности, прячем остальное
        if (mpDifficultBlock != null) mpDifficultBlock.setVisibility(LinearLayout.VISIBLE);
        mpCategoryBlock.setVisibility(LinearLayout.GONE);
        mpModeBlock.setVisibility(LinearLayout.GONE);
    }



}


