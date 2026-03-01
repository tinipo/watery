package com.example.watery;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.watery.model.LoginRequest;
import com.example.watery.model.LoginResponse;
import com.example.watery.network.ApiClient;
import com.example.watery.network.ApiService;
import com.example.watery.utils.SharedPrefsHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "WATERLY_LOGIN";

    private TextInputLayout tilLogin, tilPassword;
    private TextInputEditText etLogin, etPassword;
    private MaterialSwitch switchRemember;
    private MaterialButton btnLogin, btnRegister;
    private ProgressBar progressLogin;
    private SharedPrefsHelper prefsHelper;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "=== LoginActivity onCreate ===");

        prefsHelper = new SharedPrefsHelper(this);

        if (prefsHelper.isLoggedIn()) {
            Log.d(TAG, "Пользователь уже залогинен (userId=" + prefsHelper.getUserId() + "), переходим на главный экран");
            navigateToMain();
            return;
        }

        Log.d(TAG, "Пользователь не залогинен, показываем форму входа");
        setContentView(R.layout.activity_login);

        Log.d(TAG, "Инициализация ApiClient. BASE_URL будет выведен в OkHttp логах");
        apiService = ApiClient.getApiService();
        initViews();
        setupListeners();
        Log.d(TAG, "LoginActivity готов к работе");
    }

    private void initViews() {
        tilLogin = findViewById(R.id.tilLogin);
        tilPassword = findViewById(R.id.tilPassword);
        etLogin = findViewById(R.id.etLogin);
        etPassword = findViewById(R.id.etPassword);
        switchRemember = findViewById(R.id.switchRemember);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        progressLogin = findViewById(R.id.progressLogin);
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());
        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private boolean validateFields() {
        String login = etLogin.getText() != null ? etLogin.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        boolean valid = true;

        if (login.isEmpty()) {
            tilLogin.setError("Введите логин");
            valid = false;
        } else {
            tilLogin.setError(null);
        }

        if (password.isEmpty()) {
            tilPassword.setError("Введите пароль");
            valid = false;
        } else if (password.length() < 4) {
            tilPassword.setError("Минимум 4 символа");
            valid = false;
        } else {
            tilPassword.setError(null);
        }

        Log.d(TAG, "Валидация полей: login='" + login + "', password длина=" + password.length() + ", valid=" + valid);
        return valid;
    }

    private void setLoading(boolean loading) {
        progressLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
        btnRegister.setEnabled(!loading);
    }

    private void attemptLogin() {
        Log.d(TAG, "=== Попытка ВХОДА ===");
        if (!validateFields()) return;

        String login = etLogin.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        Log.d(TAG, "[LOGIN] Отправляем запрос: login='" + login + "'");
        setLoading(true);

        Call<LoginResponse> call = apiService.login(new LoginRequest(login, password));
        Log.d(TAG, "[LOGIN] URL запроса: " + call.request().url());

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                setLoading(false);
                Log.d(TAG, "[LOGIN] HTTP код: " + response.code());
                Log.d(TAG, "[LOGIN] HTTP сообщение: " + response.message());

                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse body = response.body();
                    Log.d(TAG, "[LOGIN] Ответ: success=" + body.isSuccess()
                            + ", userId=" + body.getUserId()
                            + ", token=" + body.getToken()
                            + ", message=" + body.getMessage());

                    if (body.isSuccess()) {
                        onLoginSuccess(body);
                    } else {
                        String msg = body.getMessage() != null ? body.getMessage() : getString(R.string.error_login_failed);
                        Log.w(TAG, "[LOGIN] Сервер вернул ошибку: " + msg);
                        Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG).show();
                    }
                } else {
                    Log.e(TAG, "[LOGIN] Ответ не успешный. Код: " + response.code());
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "null";
                        Log.e(TAG, "[LOGIN] Error body: " + errorBody);
                    } catch (Exception e) {
                        Log.e(TAG, "[LOGIN] Не удалось прочитать error body", e);
                    }
                    Toast.makeText(LoginActivity.this,
                            getString(R.string.error_login_failed) + " (код " + response.code() + ")",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                setLoading(false);
                Log.e(TAG, "[LOGIN] ❌ СЕТЕВАЯ ОШИБКА: " + t.getClass().getSimpleName() + ": " + t.getMessage(), t);
                Toast.makeText(LoginActivity.this,
                        "Ошибка сети: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void attemptRegister() {
        Log.d(TAG, "=== Попытка РЕГИСТРАЦИИ ===");
        if (!validateFields()) return;

        String login = etLogin.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        Log.d(TAG, "[REGISTER] Отправляем запрос: login='" + login + "'");
        setLoading(true);

        Call<LoginResponse> call = apiService.register(new LoginRequest(login, password));
        Log.d(TAG, "[REGISTER] URL запроса: " + call.request().url());

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                setLoading(false);
                Log.d(TAG, "[REGISTER] HTTP код: " + response.code());
                Log.d(TAG, "[REGISTER] HTTP сообщение: " + response.message());

                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse body = response.body();
                    Log.d(TAG, "[REGISTER] Ответ: success=" + body.isSuccess()
                            + ", userId=" + body.getUserId()
                            + ", token=" + body.getToken()
                            + ", message=" + body.getMessage());

                    if (body.isSuccess()) {
                        Log.d(TAG, "[REGISTER] ✅ Регистрация успешна!");
                        Toast.makeText(LoginActivity.this,
                                getString(R.string.success_register), Toast.LENGTH_SHORT).show();
                        onLoginSuccess(body);
                    } else {
                        String msg = body.getMessage() != null ? body.getMessage() : getString(R.string.error_register_failed);
                        Log.w(TAG, "[REGISTER] Сервер вернул ошибку: " + msg);
                        Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG).show();
                    }
                } else {
                    Log.e(TAG, "[REGISTER] Ответ не успешный. Код: " + response.code());
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "null";
                        Log.e(TAG, "[REGISTER] Error body: " + errorBody);
                    } catch (Exception e) {
                        Log.e(TAG, "[REGISTER] Не удалось прочитать error body", e);
                    }
                    Toast.makeText(LoginActivity.this,
                            getString(R.string.error_register_failed) + " (код " + response.code() + ")",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                setLoading(false);
                Log.e(TAG, "[REGISTER] ❌ СЕТЕВАЯ ОШИБКА: " + t.getClass().getSimpleName() + ": " + t.getMessage(), t);
                Toast.makeText(LoginActivity.this,
                        "Ошибка сети: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void onLoginSuccess(LoginResponse response) {
        Log.d(TAG, "Сохраняем сессию: userId=" + response.getUserId() + ", remember=" + switchRemember.isChecked());
        prefsHelper.saveUserId(response.getUserId());
        prefsHelper.saveToken(response.getToken());
        prefsHelper.saveLogin(etLogin.getText().toString().trim());
        prefsHelper.setRememberMe(switchRemember.isChecked());
        navigateToMain();
    }

    private void navigateToMain() {
        Log.d(TAG, "Переходим на MainActivity");
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
