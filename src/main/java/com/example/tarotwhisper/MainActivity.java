package com.example.tarotwhisper;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "BTN_DEBUG";

    private EditText questionInput;
    private Button btnClassicSpread, btnLoveSpread, btnDailyCard, btnAnswerQuestion, btnHistory, btnProfile;
    private TextView userGreeting;
    private LottieAnimationView starAnimation;
    private SharedPreferences prefs;
    private AchievementsManager achievements;
    private int totalReadings = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        loadUserData();
        initAchievements();
        scheduleDailyNotification();
        checkNotificationIntent();

        // 🔥 ПРИНУДИТЕЛЬНО СТАВИМ ФОН + ЛОГИ
        applyDebugBackground(btnClassicSpread);
        applyDebugBackground(btnLoveSpread);
        applyDebugBackground(btnDailyCard);
        applyDebugBackground(btnAnswerQuestion);
        applyDebugBackground(btnHistory);
        applyDebugBackground(btnProfile);

        btnClassicSpread.setOnClickListener(v -> startReading("Классический расклад", 3));
        btnLoveSpread.setOnClickListener(v -> startReading("Расклад на отношения", 5));
        btnDailyCard.setOnClickListener(v -> showDailyCard());
        btnAnswerQuestion.setOnClickListener(v -> startReadingFromInput());
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        btnProfile.setOnClickListener(v -> showProfileDialog());
    }

    private void initAchievements() {
        achievements = new AchievementsManager(this);
        totalReadings = achievements.getReadingsCount();

        // Проверка достижения "Полуночница"
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        boolean isMidnight = (hour >= 0 && hour <= 4);
        achievements.checkAndUnlock(totalReadings, isMidnight);
    }

    private void scheduleDailyNotification() {
        DailyCardScheduler.scheduleDailyNotification(this);
    }

    private void checkNotificationIntent() {
        if (getIntent().getBooleanExtra("fromNotification", false)) {
            String dailyCard = getIntent().getStringExtra("dailyCard");
            if (dailyCard != null && !dailyCard.isEmpty()) {
                Toast.makeText(this, "🔮 Ваша карта дня: " + dailyCard, Toast.LENGTH_LONG).show();
                // Открываем карту дня сразу
                Intent intent = new Intent(MainActivity.this, CardRevealActivity.class);
                intent.putExtra("question", "Карта дня: " + dailyCard);
                intent.putExtra("spreadType", 1);
                intent.putExtra("dailyCardName", dailyCard);
                startActivity(intent);
            }
        }
    }

    private void incrementReadingsCount() {
        totalReadings++;
        prefs.edit().putInt("totalReadings", totalReadings).apply();
        achievements.checkAndUnlock(totalReadings, isMidnightNow());
    }

    private boolean isMidnightNow() {
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        return (hour >= 0 && hour <= 4);
    }

    private void applyDebugBackground(Button btn) {
        if (btn == null) return;

        // 👉 ПРИНУДИТЕЛЬНО ставим drawable
        btn.setBackgroundResource(R.drawable.menu_button_bg);

        // 👉 логируем что реально применилось
        btn.post(() -> {
            Drawable bg = btn.getBackground();
            Log.d(TAG, btn.getId() + " background = " + (bg != null ? bg.getClass().getSimpleName() : "NULL"));
        });

        // 👉 эффект "нажатия"
        btn.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.setScaleY(0.95f);
                v.setScaleX(0.97f);
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.setScaleY(1f);
                v.setScaleX(1f);
            }
            return false;
        });
    }

    private void initViews() {
        questionInput = findViewById(R.id.questionInput);
        btnClassicSpread = findViewById(R.id.btnClassicSpread);
        btnLoveSpread = findViewById(R.id.btnLoveSpread);
        btnDailyCard = findViewById(R.id.btnDailyCard);
        btnAnswerQuestion = findViewById(R.id.btnAnswerQuestion);
        btnHistory = findViewById(R.id.btnHistory);
        btnProfile = findViewById(R.id.btnProfile);
        userGreeting = findViewById(R.id.userGreeting);

        starAnimation = findViewById(R.id.starAnimation);
        if (starAnimation != null) {
            starAnimation.playAnimation();
        }

        prefs = getSharedPreferences("TarotPrefs", MODE_PRIVATE);
    }

    private void startReading(String title, int spreadType) {
        incrementReadingsCount();

        Intent intent = new Intent(MainActivity.this, CardRevealActivity.class);
        intent.putExtra("question", title);
        intent.putExtra("spreadType", spreadType);
        startActivity(intent);
    }

    private void startReadingFromInput() {
        String question = questionInput.getText().toString().trim();
        if (question.isEmpty()) {
            Toast.makeText(this, "🔮 Задайте вопрос в поле выше", Toast.LENGTH_SHORT).show();
            return;
        }

        incrementReadingsCount();

        Intent intent = new Intent(MainActivity.this, CardRevealActivity.class);
        intent.putExtra("question", question);
        intent.putExtra("spreadType", 1);
        startActivity(intent);
    }

    private void loadUserData() {
        String userName = prefs.getString("userName", "");
        if (userName.isEmpty()) {
            userGreeting.setText("✨ Добро пожаловать, путница! ✨");
        } else {
            userGreeting.setText("✨ С возвращением, " + userName + "! ✨");
        }
    }

    private void showProfileDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_profile, null);
        android.widget.EditText nameInput = dialogView.findViewById(R.id.profileName);
        android.widget.EditText birthInput = dialogView.findViewById(R.id.profileBirth);

        String savedName = prefs.getString("userName", "");
        String savedBirth = prefs.getString("userBirth", "");
        if (!savedName.isEmpty()) nameInput.setText(savedName);
        if (!savedBirth.isEmpty()) birthInput.setText(savedBirth);

        builder.setTitle("🔮 Твои магические данные")
                .setView(dialogView)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    String birth = birthInput.getText().toString().trim();

                    SharedPreferences.Editor editor = prefs.edit();
                    if (!name.isEmpty()) editor.putString("userName", name);
                    if (!birth.isEmpty()) editor.putString("userBirth", birth);
                    editor.apply();

                    userGreeting.setText("✨ С возвращением, " + name + "! ✨");
                    Toast.makeText(this, "✨ Данные сохранены ✨", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showDailyCard() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        prefs.edit().putString("dailyCardDate", today).apply();

        incrementReadingsCount();

        Intent intent = new Intent(MainActivity.this, CardRevealActivity.class);
        intent.putExtra("question", "Какая карта дня для меня?");
        intent.putExtra("spreadType", 1);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (starAnimation != null && !starAnimation.isAnimating()) {
            starAnimation.playAnimation();
        }
    }
}