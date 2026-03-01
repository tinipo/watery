package com.example.watery.services;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.watery.R;
import com.example.watery.model.UserStatus;
import com.example.watery.network.ApiClient;
import com.example.watery.network.ApiService;
import com.example.watery.utils.NotificationHelper;
import com.example.watery.utils.SharedPrefsHelper;

import java.io.IOException;
import java.util.Locale;

import retrofit2.Response;

public class ReminderWorker extends Worker {

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        SharedPrefsHelper prefsHelper = new SharedPrefsHelper(context);

        int userId = prefsHelper.getUserId();
        if (userId <= 0) {
            return Result.success();
        }

        try {
            ApiService apiService = ApiClient.getApiService();
            Response<UserStatus> response = apiService.getUserStatus(userId).execute();

            if (response.isSuccessful() && response.body() != null) {
                UserStatus status = response.body();

                if (status.getTodayProgress() != null) {
                    int drunk = status.getTodayProgress().getDrunk();
                    int norm = status.getTodayProgress().getNorm();

                    if (norm > 0) {
                        float ratio = (float) drunk / norm;

                        if (ratio < 0.7f) {
                            float remaining = (norm - drunk) / 1000f;
                            String plantName = (status.getCurrentPlant() != null)
                                    ? status.getCurrentPlant().getName()
                                    : "растение";

                            String title = context.getString(R.string.notification_title);
                            String text = String.format(Locale.getDefault(),
                                    context.getString(R.string.notification_text), remaining);

                            title = "Ваш " + plantName + " хочет пить!";

                            NotificationHelper.sendReminder(context, title, text);
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            return Result.retry();
        }

        return Result.success();
    }
}
