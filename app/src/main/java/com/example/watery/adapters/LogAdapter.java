package com.example.watery.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.watery.R;
import com.example.watery.model.WaterLog;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LogAdapter extends RecyclerView.Adapter<LogAdapter.LogViewHolder> {

    private final Context context;
    private final List<WaterLog> logs;
    private final SimpleDateFormat inputFormat;
    private final SimpleDateFormat outputDateFormat;
    private final SimpleDateFormat outputTimeFormat;

    public LogAdapter(Context context) {
        this.context = context;
        this.logs = new ArrayList<>();
        this.inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        this.outputDateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        this.outputTimeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    }

    public void setLogs(List<WaterLog> newLogs) {
        logs.clear();
        if (newLogs != null) {
            logs.addAll(newLogs);
        }
        notifyDataSetChanged();
    }

    public int getTodayTotal() {
        int total = 0;
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        for (WaterLog log : logs) {
            if (log.getRecordedAt() != null && log.getRecordedAt().startsWith(today)) {
                total += log.getVolume();
            }
        }
        return total;
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_water_log, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        WaterLog log = logs.get(position);

        holder.tvVolume.setText(String.format(Locale.getDefault(), "%d мл", log.getVolume()));

        if (log.getRecordedAt() != null) {
            try {
                Date date = inputFormat.parse(log.getRecordedAt());
                if (date != null) {
                    String dateStr = outputDateFormat.format(date);
                    String timeStr = outputTimeFormat.format(date);
                    holder.tvTime.setText(dateStr + " " + timeStr);
                }
            } catch (ParseException e) {
                holder.tvTime.setText(log.getRecordedAt());
            }
        } else {
            holder.tvTime.setText("—");
        }
    }

    @Override
    public int getItemCount() {
        return logs.size();
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView tvVolume, tvTime;

        LogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVolume = itemView.findViewById(R.id.tvVolume);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}
