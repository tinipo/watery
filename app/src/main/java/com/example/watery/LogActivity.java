package com.example.watery;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.watery.adapters.LogAdapter;
import com.example.watery.model.WaterLog;
import com.example.watery.network.ApiClient;
import com.example.watery.network.ApiService;
import com.example.watery.utils.SharedPrefsHelper;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LogActivity extends AppCompatActivity {

    private RecyclerView rvLogs;
    private ProgressBar progressLog;
    private TextView tvTodayTotal, tvEmpty;
    private ImageView btnBack;

    private LogAdapter adapter;
    private ApiService apiService;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log);

        apiService = ApiClient.getApiService();
        userId = new SharedPrefsHelper(this).getUserId();

        initViews();
        setupRecyclerView();
        loadLogs();
    }

    private void initViews() {
        rvLogs = findViewById(R.id.rvLogs);
        progressLog = findViewById(R.id.progressLog);
        tvTodayTotal = findViewById(R.id.tvTodayTotal);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new LogAdapter(this);
        rvLogs.setLayoutManager(new LinearLayoutManager(this));
        rvLogs.setAdapter(adapter);
    }

    private void loadLogs() {
        progressLog.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        apiService.getLogs(userId).enqueue(new Callback<List<WaterLog>>() {
            @Override
            public void onResponse(Call<List<WaterLog>> call, Response<List<WaterLog>> response) {
                progressLog.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    List<WaterLog> logs = response.body();

                    if (logs.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        rvLogs.setVisibility(View.GONE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                        rvLogs.setVisibility(View.VISIBLE);
                        adapter.setLogs(logs);

                        int todayTotal = adapter.getTodayTotal();
                        tvTodayTotal.setText(String.format(Locale.getDefault(),
                                getString(R.string.log_total_today), todayTotal));
                    }
                } else {
                    tvEmpty.setVisibility(View.VISIBLE);
                    rvLogs.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<WaterLog>> call, Throwable t) {
                progressLog.setVisibility(View.GONE);
                Toast.makeText(LogActivity.this,
                        getString(R.string.error_network), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
