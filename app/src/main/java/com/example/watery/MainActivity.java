package com.example.watery;

import android.animation.ObjectAnimator;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.watery.model.UserStatus;
import com.example.watery.model.WaterRequest;
import com.example.watery.model.WaterResponse;
import com.example.watery.network.ApiClient;
import com.example.watery.network.ApiService;
import com.example.watery.services.ReminderWorker;
import com.example.watery.utils.NotificationHelper;
import com.example.watery.utils.SharedPrefsHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ImageView ivPlant;
    private TextView tvPlantName, tvPlantStage, tvCoins, tvWaterProgress, tvNoPlant;
    private ProgressBar progressHealth, progressWater;
    private MaterialButton btnWater200, btnWater500, btnWaterCustom;
    private BottomNavigationView bottomNav;

    private SharedPrefsHelper prefsHelper;
    private ApiService apiService;
    private int userId;

    private int currentStage = 0;
    private int currentSaturation = 0;
    private int todayDrunk = 0;
    private int todayNorm = 2000;
    private int coinBalance = 0;
    private String plantName = "";
    private boolean hasActivePlant = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefsHelper = new SharedPrefsHelper(this);
        apiService = ApiClient.getApiService();
        userId = prefsHelper.getUserId();

        if (userId <= 0) {
            navigateToLogin();
            return;
        }

        initViews();
        setupListeners();
        setupBottomNav();
        scheduleReminders();

        NotificationHelper.createNotificationChannel(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (userId > 0) {
            loadUserStatus();
        }
    }

    private void initViews() {
        ivPlant = findViewById(R.id.ivPlant);
        tvPlantName = findViewById(R.id.tvPlantName);
        tvPlantStage = findViewById(R.id.tvPlantStage);
        tvCoins = findViewById(R.id.tvCoins);
        tvWaterProgress = findViewById(R.id.tvWaterProgress);
        tvNoPlant = findViewById(R.id.tvNoPlant);
        progressHealth = findViewById(R.id.progressHealth);
        progressWater = findViewById(R.id.progressWater);
        btnWater200 = findViewById(R.id.btnWater200);
        btnWater500 = findViewById(R.id.btnWater500);
        btnWaterCustom = findViewById(R.id.btnWaterCustom);
        bottomNav = findViewById(R.id.bottomNav);
    }

    private void setupListeners() {
        btnWater200.setOnClickListener(v -> addWater(200));
        btnWater500.setOnClickListener(v -> addWater(500));
        btnWaterCustom.setOnClickListener(v -> showCustomVolumeDialog());
    }

    private void setupBottomNav() {
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_shop) {
                startActivity(new Intent(this, ShopActivity.class));
                return true;
            } else if (id == R.id.nav_log) {
                startActivity(new Intent(this, LogActivity.class));
                return true;
            } else if (id == R.id.nav_logout) {
                logout();
                return true;
            }
            return false;
        });
    }

    private void loadUserStatus() {
        apiService.getUserStatus(userId).enqueue(new Callback<UserStatus>() {
            @Override
            public void onResponse(Call<UserStatus> call, Response<UserStatus> response) {
                if (response.isSuccessful() && response.body() != null) {
                    updateUI(response.body());
                }
            }

            @Override
            public void onFailure(Call<UserStatus> call, Throwable t) {
                Toast.makeText(MainActivity.this,
                        getString(R.string.error_network), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI(UserStatus status) {
        coinBalance = status.getCoinBalance();
        tvCoins.setText(String.valueOf(coinBalance));

        if (status.getTodayProgress() != null) {
            todayDrunk = status.getTodayProgress().getDrunk();
            todayNorm = status.getTodayProgress().getNorm();
            if (todayNorm <= 0) todayNorm = 2000;
        }
        updateWaterProgress();

        if (status.getCurrentPlant() != null) {
            hasActivePlant = true;
            tvNoPlant.setVisibility(View.GONE);
            ivPlant.setVisibility(View.VISIBLE);
            tvPlantName.setVisibility(View.VISIBLE);
            tvPlantStage.setVisibility(View.VISIBLE);

            plantName = status.getCurrentPlant().getName();
            currentStage = status.getCurrentPlant().getStage();
            currentSaturation = status.getCurrentPlant().getSaturation();

            tvPlantName.setText(plantName);
            updatePlantImage(currentStage, currentSaturation);
            updateHealthBar(currentSaturation);
        } else {
            hasActivePlant = false;
            tvNoPlant.setVisibility(View.VISIBLE);
            ivPlant.setVisibility(View.GONE);
            tvPlantName.setVisibility(View.GONE);
            tvPlantStage.setVisibility(View.GONE);
        }
    }

    private void updatePlantImage(int stage, int saturation) {
        if (saturation <= 0) {
            ivPlant.setImageResource(R.drawable.plant_wilted);
            tvPlantStage.setText(R.string.plant_stage_wilted);
            return;
        }

        switch (stage) {
            case 0:
                ivPlant.setImageResource(R.drawable.plant_sprout);
                tvPlantStage.setText(R.string.plant_stage_sprout);
                break;
            case 1:
                ivPlant.setImageResource(R.drawable.plant_small);
                tvPlantStage.setText(R.string.plant_stage_small);
                break;
            case 2:
                ivPlant.setImageResource(R.drawable.plant_medium);
                tvPlantStage.setText(R.string.plant_stage_medium);
                break;
            case 3:
            default:
                ivPlant.setImageResource(R.drawable.plant_large);
                tvPlantStage.setText(R.string.plant_stage_large);
                break;
        }
    }

    private void updateHealthBar(int saturation) {
        int healthPercent = Math.max(0, Math.min(100, saturation));
        ObjectAnimator animator = ObjectAnimator.ofInt(progressHealth, "progress", healthPercent);
        animator.setDuration(500);
        animator.start();
    }

    private void updateWaterProgress() {
        float drunkLiters = todayDrunk / 1000f;
        float normLiters = todayNorm / 1000f;
        tvWaterProgress.setText(String.format(Locale.getDefault(),
                getString(R.string.water_progress_format), drunkLiters, normLiters));

        int percent = todayNorm > 0 ? (int) ((todayDrunk * 100f) / todayNorm) : 0;
        percent = Math.min(100, percent);

        ObjectAnimator animator = ObjectAnimator.ofInt(progressWater, "progress", percent);
        animator.setDuration(500);
        animator.start();
    }

    private void addWater(int volumeMl) {
        animatePlant();

        apiService.addWater(new WaterRequest(userId, volumeMl)).enqueue(new Callback<WaterResponse>() {
            @Override
            public void onResponse(Call<WaterResponse> call, Response<WaterResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    WaterResponse wr = response.body();

                    if (wr.isSuccess()) {
                        todayDrunk = wr.getTodayTotal();
                        currentSaturation = wr.getNewSaturation();
                        currentStage = wr.getNewStage();

                        updateWaterProgress();
                        updatePlantImage(currentStage, currentSaturation);
                        updateHealthBar(currentSaturation);

                        if (wr.getCoinsEarned() > 0) {
                            coinBalance += wr.getCoinsEarned();
                            tvCoins.setText(String.valueOf(coinBalance));
                            Toast.makeText(MainActivity.this,
                                    String.format(getString(R.string.coins_earned), wr.getCoinsEarned()),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<WaterResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this,
                        getString(R.string.error_network), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void animatePlant() {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(ivPlant, "scaleX", 1f, 1.15f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(ivPlant, "scaleY", 1f, 1.15f, 1f);
        scaleX.setDuration(400);
        scaleY.setDuration(400);
        scaleX.setInterpolator(new OvershootInterpolator());
        scaleY.setInterpolator(new OvershootInterpolator());
        scaleX.start();
        scaleY.start();
    }

    private void showCustomVolumeDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.custom_volume_title));

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint(getString(R.string.custom_volume_hint));
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        input.setPadding(padding, padding, padding, padding);
        builder.setView(input);

        builder.setPositiveButton(getString(R.string.btn_ok), (dialog, which) -> {
            String text = input.getText().toString().trim();
            if (!text.isEmpty()) {
                try {
                    int volume = Integer.parseInt(text);
                    if (volume > 0 && volume <= 5000) {
                        addWater(volume);
                    } else {
                        Toast.makeText(this, "Введите от 1 до 5000 мл", Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Некорректное значение", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton(getString(R.string.btn_cancel), (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void scheduleReminders() {
        PeriodicWorkRequest reminderWork = new PeriodicWorkRequest.Builder(
                ReminderWorker.class, 4, TimeUnit.HOURS)
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "waterly_reminder",
                ExistingPeriodicWorkPolicy.KEEP,
                reminderWork
        );
    }

    private void logout() {
        prefsHelper.clearSession();
        navigateToLogin();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
