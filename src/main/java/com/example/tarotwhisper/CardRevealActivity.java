package com.example.tarotwhisper;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.BounceInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import pl.droidsonroids.gif.GifImageView;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CardRevealActivity extends AppCompatActivity {
    private TextView predictionText, questionDisplay;
    private Button saveButton, backButton;
    private ProgressBar progressBar;
    private ImageView deckImageView;
    private View deckContainer;
    private LinearLayout threeCardsLayout, celticLayout;
    private FrameLayout particleContainer;

    private String currentQuestion;
    private int spreadType;
    private List<CardInfo> drawnCards = new ArrayList<>();
    private String fullPrediction = "";
    private boolean isDrawing = false;
    private boolean isJokerCard = false;
    private static int readingCount = 0;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private FrameLayout card1Container, card2Container, card3Container;
    private FrameLayout[] posContainers = new FrameLayout[11];

    private final String[][] TAROT_CARDS = {
            {"card_00", "0. Шут", "Новое начало, спонтанность"},
            {"card_01", "I. Маг", "Сила воли, ресурсы"},
            {"card_02", "II. Верховная Жрица", "Интуиция, тайны"},
            {"card_03", "III. Императрица", "Творчество, забота"},
            {"card_04", "IV. Император", "Структура, стабильность"},
            {"card_05", "V. Иерофант", "Традиции, наставничество"},
            {"card_06", "VI. Влюблённые", "Выбор, любовь"},
            {"card_07", "VII. Колесница", "Победа, движение"},
            {"card_08", "VIII. Сила", "Мужество, терпение"},
            {"card_09", "IX. Отшельник", "Самоанализ, мудрость"},
            {"card_10", "X. Колесо Фортуны", "Перемены, удача"},
            {"card_11", "XI. Справедливость", "Честность, баланс"},
            {"card_12", "XII. Повешенный", "Новая перспектива"},
            {"card_13", "XIII. Смерть", "Трансформация"},
            {"card_14", "XIV. Умеренность", "Баланс, гармония"},
            {"card_15", "XV. Дьявол", "Освобождение от зависимостей"},
            {"card_16", "XVI. Башня", "Внезапные перемены"},
            {"card_17", "XVII. Звезда", "Надежда, вдохновение"},
            {"card_18", "XVIII. Луна", "Интуиция, сны"},
            {"card_19", "XIX. Солнце", "Радость, успех"},
            {"card_20", "XX. Суд", "Возрождение"},
            {"card_21", "XXI. Мир", "Завершение, награда"}
    };

    private static class CardInfo {
        String imageName, name, meaning, position;
        CardInfo(String imageName, String name, String meaning, String position) {
            this.imageName = imageName;
            this.name = name;
            this.meaning = meaning;
            this.position = position;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_card_reveal);

        questionDisplay = findViewById(R.id.questionDisplay);
        predictionText = findViewById(R.id.predictionText);
        saveButton = findViewById(R.id.saveButton);
        backButton = findViewById(R.id.backButton);
        progressBar = findViewById(R.id.progressBar);
        deckImageView = findViewById(R.id.deckImageView);
        deckContainer = findViewById(R.id.DeckContainer);
        threeCardsLayout = findViewById(R.id.threeCardsLayout);
        celticLayout = findViewById(R.id.celticLayout);
        particleContainer = findViewById(R.id.particleContainer);

        card1Container = findViewById(R.id.card1Container);
        card2Container = findViewById(R.id.card2Container);
        card3Container = findViewById(R.id.card3Container);

        for (int i = 1; i <= 10; i++) {
            int resId = getResources().getIdentifier("pos" + i + "Container", "id", getPackageName());
            if (resId != 0) {
                posContainers[i] = findViewById(resId);
            }
        }

        currentQuestion = getIntent().getStringExtra("question");
        spreadType = getIntent().getIntExtra("spreadType", 1);

        questionDisplay.setText("❓ " + currentQuestion);

        if (spreadType == 10) {
            threeCardsLayout.setVisibility(View.GONE);
            celticLayout.setVisibility(View.VISIBLE);
        } else {
            threeCardsLayout.setVisibility(View.VISIBLE);
            celticLayout.setVisibility(View.GONE);
        }

        startShuffleAnimation();

        deckContainer.setOnClickListener(v -> {
            if (!isDrawing) startDrawingCards();
        });

        saveButton.setOnClickListener(v -> saveToHistory());
        backButton.setOnClickListener(v -> finish());
    }

    private void startShuffleAnimation() {
        Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
        deckImageView.startAnimation(shake);

        RotateAnimation rotate = new RotateAnimation(0, 360,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        rotate.setDuration(800);
        rotate.setRepeatCount(2);
        deckImageView.startAnimation(rotate);
    }

    private void startDrawingCards() {
        isDrawing = true;
        deckContainer.setClickable(false);

        Random random = new Random();
        drawnCards.clear();

        readingCount++;
        isJokerCard = (readingCount % 10 == 0);

        int cardsToDraw = (spreadType == 10) ? 10 : (spreadType == 3 ? 3 : 1);

        if (spreadType == 10) {
            for (int i = 1; i <= 10; i++) {
                if (posContainers[i] != null) {
                    posContainers[i].removeAllViews();
                    posContainers[i].setVisibility(View.GONE);
                }
            }
        } else {
            if (card1Container != null) card1Container.removeAllViews();
            if (card2Container != null) card2Container.removeAllViews();
            if (card3Container != null) card3Container.removeAllViews();
            if (card1Container != null) card1Container.setVisibility(View.GONE);
            if (card2Container != null) card2Container.setVisibility(View.GONE);
            if (card3Container != null) card3Container.setVisibility(View.GONE);
        }

        String[] celticPositions = {
                "", "",
                "🔴 Суть проблемы",
                "⚡ То, что перекрывает",
                "🌿 Основа (прошлое)",
                "🌙 То, что над головой",
                "💪 То, что под ногами",
                "📖 Прошлое (то, что уходит)",
                "✨ Будущее (то, что грядёт)",
                "😊 Надежды и страхи",
                "🔮 Итог"
        };

        for (int i = 0; i < cardsToDraw; i++) {
            final int index = i + 1;
            final String positionName = (spreadType == 10) ? celticPositions[index] : "";
            mainHandler.postDelayed(() -> {
                String cardImageName, cardName, cardMeaning;

                if (isJokerCard && index == 1) {
                    cardImageName = "card_joker";
                    cardName = "🃏 ДЖОКЕР";
                    cardMeaning = "Сюрприз, удача, неожиданный поворот";
                    showConfetti();
                } else {
                    int cardIndex = random.nextInt(TAROT_CARDS.length);
                    cardImageName = TAROT_CARDS[cardIndex][0];
                    cardName = TAROT_CARDS[cardIndex][1];
                    cardMeaning = TAROT_CARDS[cardIndex][2];
                }

                String pos = (spreadType == 3) ? getPositionFor3Cards(index) : positionName;
                CardInfo card = new CardInfo(cardImageName, cardName, cardMeaning, pos);
                drawnCards.add(card);
                FrameLayout target = getTargetContainer(index);
                if (target != null) {
                    if (spreadType != 10 && index == 1) {
                        showSmokeEffect(target, () -> addFallingCard(card, target, index));
                    } else {
                        addFallingCard(card, target, index);
                    }
                }
            }, i * (spreadType == 10 ? 350 : 600));
        }

        long delay = (spreadType == 10) ? 4000 : (spreadType == 3 ? 3000 : 1500);
        mainHandler.postDelayed(() -> generatePrediction(), delay);
    }

    private void showConfetti() {
        ViewGroup root = (ViewGroup) findViewById(android.R.id.content);
        Random random = new Random();
        for (int i = 0; i < 150; i++) {
            final View confetti = new View(this);
            confetti.setBackgroundColor(Color.rgb(
                    random.nextInt(256),
                    random.nextInt(256),
                    random.nextInt(256)
            ));
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(15, 15);
            params.leftMargin = random.nextInt(root.getWidth());
            params.topMargin = -50;
            confetti.setLayoutParams(params);
            root.addView(confetti);

            confetti.animate()
                    .translationYBy(root.getHeight() + 100)
                    .rotationBy(360)
                    .alpha(0f)
                    .setDuration(1500)
                    .withEndAction(() -> root.removeView(confetti))
                    .start();
        }
    }

    private String getPositionFor3Cards(int index) {
        if (index == 1) return "🔮 Прошлое";
        if (index == 2) return "✨ Настоящее";
        return "🌟 Будущее";
    }

    private void showSmokeEffect(FrameLayout target, Runnable afterSmoke) {
        try {
            GifImageView smokeView = new GifImageView(this);
            smokeView.setLayoutParams(new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
            ));
            smokeView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            smokeView.setImageResource(R.drawable.smoke);
            smokeView.setAlpha(0.9f);

            target.addView(smokeView);

            smokeView.postDelayed(() -> {
                smokeView.animate().alpha(0f).setDuration(500).withEndAction(() -> {
                    target.removeView(smokeView);
                    if (afterSmoke != null) afterSmoke.run();
                }).start();
            }, 800);
        } catch (Exception e) {
            if (afterSmoke != null) afterSmoke.run();
        }
    }

    private void addFallingCard(CardInfo card, FrameLayout target, int position) {
        target.setVisibility(View.VISIBLE);

        int layoutId = (spreadType == 10) ? R.layout.item_card_small : R.layout.item_card_image;
        View cardView = getLayoutInflater().inflate(layoutId, target, false);

        ImageView cardImage = cardView.findViewById(R.id.cardImage);
        TextView posText = cardView.findViewById(R.id.cardPosition);
        TextView nameText = cardView.findViewById(R.id.cardName);

        if (posText != null && spreadType == 10) posText.setText(card.position);
        String shortName = card.name.replaceAll("^[IVX]+\\.\\s*", "");
        nameText.setText(shortName);

        int resourceId = getResources().getIdentifier(card.imageName, "drawable", getPackageName());
        if (resourceId != 0) {
            cardImage.setImageResource(resourceId);
        } else {
            cardImage.setImageResource(R.drawable.card_back);
        }

        // Анимация падения
        cardView.setY(-500f);
        cardView.setAlpha(0f);
        cardView.setRotationX(30f);

        target.addView(cardView);

        // Эффект свечения при нажатии
        cardView.setOnClickListener(v -> applyGlowEffect(v));

        cardView.animate()
                .y(0f)
                .alpha(1f)
                .rotationX(0f)
                .setDuration(600)
                .setStartDelay(position * 150)
                .setInterpolator(new BounceInterpolator())
                .start();
    }

    private void applyGlowEffect(View cardView) {
        // Сохраняем оригинальный фон
        Drawable originalBackground = cardView.getBackground();

        // Золотая обводка (временная)
        cardView.setBackgroundResource(R.drawable.glow_effect);

        // Подъём карты
        ObjectAnimator elevationAnimator = ObjectAnimator.ofFloat(cardView, "elevation", 8f, 30f);
        elevationAnimator.setDuration(200);
        elevationAnimator.setRepeatMode(ValueAnimator.REVERSE);
        elevationAnimator.setRepeatCount(1);
        elevationAnimator.start();

        // Лёгкое увеличение
        cardView.animate()
                .scaleX(1.05f)
                .scaleY(1.05f)
                .setDuration(150)
                .withEndAction(() -> {
                    cardView.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(150)
                            .start();
                })
                .start();

        // Возврат фона после свечения
        new Handler().postDelayed(() -> {
            cardView.setBackground(originalBackground);
        }, 300);

        // Вибрация
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(30);
            }
        }
    }

    private FrameLayout getTargetContainer(int position) {
        if (spreadType == 3) {
            if (position == 1) return card1Container;
            if (position == 2) return card2Container;
            if (position == 3) return card3Container;
        } else if (spreadType == 10) {
            return posContainers[position];
        } else {
            return card2Container;
        }
        return null;
    }

    private void generatePrediction() {
        progressBar.setVisibility(ProgressBar.VISIBLE);
        predictionText.setText("🔮 Карты шепчут...");

        StringBuilder cardsInfo = new StringBuilder();
        for (CardInfo card : drawnCards) {
            cardsInfo.append(card.position).append(": ").append(card.name)
                    .append(" (").append(card.meaning).append(")\n");
        }

        GeminiHelper helper = new GeminiHelper();
        helper.generatePrediction(currentQuestion, cardsInfo.toString(), "", new GeminiHelper.PredictionCallback() {
            @Override
            public void onSuccess(String prediction) {
                runOnUiThread(() -> {
                    fullPrediction = prediction;
                    predictionText.setText(prediction);
                    progressBar.setVisibility(ProgressBar.GONE);
                    isDrawing = false;
                    startStarRain();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    fullPrediction = "✨ " + cardsInfo.toString() + "\n\n" +
                            "Твой вопрос: «" + currentQuestion + "».\n\n" +
                            "Доверься своей интуиции — она подскажет правильный путь! 🌙✨";
                    predictionText.setText(fullPrediction);
                    progressBar.setVisibility(ProgressBar.GONE);
                    isDrawing = false;
                    startStarRain();
                });
            }
        });
    }

    private void startStarRain() {
        final Random random = new Random();

        mainHandler.postDelayed(() -> {
            for (int i = 0; i < 50; i++) {
                final View star = new View(this);
                star.setBackgroundResource(R.drawable.ic_star_small);
                int size = 8 + random.nextInt(12);
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
                params.leftMargin = random.nextInt(particleContainer.getWidth() - size);
                params.topMargin = -50;
                star.setLayoutParams(params);
                star.setAlpha(0.8f);

                particleContainer.addView(star);

                star.animate()
                        .translationYBy(particleContainer.getHeight() + 100)
                        .rotationBy(360)
                        .alpha(0f)
                        .setDuration(1200 + random.nextInt(1000))
                        .setInterpolator(new AccelerateInterpolator())
                        .withEndAction(() -> particleContainer.removeView(star))
                        .start();
            }
        }, 500);
    }

    private void saveToHistory() {
        if (fullPrediction.isEmpty()) {
            Toast.makeText(this, "Подожди, магия ещё работает... ✨", Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            try {
                StringBuilder cardsText = new StringBuilder();
                for (CardInfo card : drawnCards) {
                    cardsText.append(card.position).append(": ").append(card.name).append("\n");
                }

                HistoryEntry entry = new HistoryEntry(
                        currentQuestion,
                        cardsText.toString(),
                        fullPrediction,
                        new Date()
                );
                TarotDatabase.getInstance(this).historyDao().insert(entry);
                mainHandler.post(() -> {
                    Toast.makeText(this, "✨ Сохранено в историю! ✨", Toast.LENGTH_SHORT).show();
                    saveButton.setEnabled(false);
                    saveButton.setText("✓ Сохранено");
                });
            } catch (Exception e) {
                mainHandler.post(() -> Toast.makeText(this, "Ошибка сохранения", Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}