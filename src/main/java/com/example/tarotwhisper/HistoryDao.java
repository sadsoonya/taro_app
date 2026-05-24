package com.example.tarotwhisper;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface HistoryDao {
    @Insert
    void insert(HistoryEntry entry);

    @Query("SELECT * FROM history ORDER BY timestamp DESC")
    List<HistoryEntry> getAll();

    @Query("DELETE FROM history")
    void clearAll();
}