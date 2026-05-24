package com.example.tarotwhisper;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import java.util.Random;

public class NotificationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String[] cards = {"Звезда", "Солнце", "Луна", "Маг", "Колесница", "Шут", "Мир"};
        String randomCard = cards[new Random().nextInt(cards.length)];

        Intent appIntent = new Intent(context, MainActivity.class);
        appIntent.putExtra("dailyCard", randomCard);
        appIntent.putExtra("fromNotification", true);
        appIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, appIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "daily_channel")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("🔮 Ваша карта дня — " + randomCard)
                .setContentText("✨ Ткните, чтобы узнать судьбу ✨")
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("daily_channel", "Карта дня", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        manager.notify(1, builder.build());
    }
}