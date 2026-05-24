package com.example.tarotwhisper.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tarotwhisper.HistoryEntry;
import com.example.tarotwhisper.R;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    private final List<HistoryEntry> historyList;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault());

    public HistoryAdapter(List<HistoryEntry> historyList) {
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryEntry entry = historyList.get(position);
        holder.dateText.setText(dateFormat.format(entry.timestamp));
        holder.questionText.setText(entry.question);
        holder.cardText.setText("🔮 " + entry.cardName);
        holder.predictionText.setText(entry.prediction);
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView dateText, questionText, cardText, predictionText;

        ViewHolder(View itemView) {
            super(itemView);
            dateText = itemView.findViewById(R.id.historyDate);
            questionText = itemView.findViewById(R.id.historyQuestion);
            cardText = itemView.findViewById(R.id.historyCard);
            predictionText = itemView.findViewById(R.id.historyPrediction);
        }
    }
}