package com.example.tarotwhisper;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "history")
public class HistoryEntry {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String question;
    public String cardName;
    public String prediction;
    public Date timestamp;

    public HistoryEntry(String question, String cardName, String prediction, Date timestamp) {
        this.question = question;
        this.cardName = cardName;
        this.prediction = prediction;
        this.timestamp = timestamp;
    }
}