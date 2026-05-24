package com.example.tarotwhisper;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import android.content.Context;

@Database(entities = {HistoryEntry.class}, version = 1)
@TypeConverters({Converters.class})  // ← ДОБАВЬ ЭТУ СТРОКУ!
public abstract class TarotDatabase extends RoomDatabase {
    public abstract HistoryDao historyDao();
    private static TarotDatabase instance;

    public static synchronized TarotDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            TarotDatabase.class, "tarot_db")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}