package com.example.tarotwhisper;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AchievementsManager {
    private SharedPreferences prefs;
    private Context context;

    public AchievementsManager(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences("Achievements", Context.MODE_PRIVATE);
    }

    public void checkAndUnlock(int readingsCount, boolean isMidnight) {
        // Достижение "Новичок"
        if (readingsCount >= 1 && !prefs.getBoolean("newbie", false)) {
            unlock("Новичок", "✨ Вы совершили своё первое гадание!");
            prefs.edit().putBoolean("newbie", true).apply();
        }

        // Достижение "Ворожея"
        if (readingsCount >= 10 && !prefs.getBoolean("fortuneTeller", false)) {
            unlock("Ворожея", "🔮 Вы уже опытная ворожея! 10 гаданий!");
            prefs.edit().putBoolean("fortuneTeller", true).apply();
        }

        // Достижение "Оракул"
        if (readingsCount >= 100 && !prefs.getBoolean("oracle", false)) {
            unlock("Оракул", "🌟 Вы достигли уровня Оракула! 100 гаданий!");
            prefs.edit().putBoolean("oracle", true).apply();
        }

        // Достижение "Полуночница"
        if (isMidnight && !prefs.getBoolean("midnight", false)) {
            unlock("Полуночница", "🌙 Вы гадали в полночь! Таинственно...");
            prefs.edit().putBoolean("midnight", true).apply();
        }
    }

    private void unlock(String title, String message) {
        Toast.makeText(context, "🏆 ДОСТИЖЕНИЕ: " + title + "\n" + message, Toast.LENGTH_LONG).show();
    }

    public int getReadingsCount() {
        return prefs.getInt("totalReadings", 0);
    }

    public void incrementReadings() {
        int count = getReadingsCount() + 1;
        prefs.edit().putInt("totalReadings", count).apply();
    }
}