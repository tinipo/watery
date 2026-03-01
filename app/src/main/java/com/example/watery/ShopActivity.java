package com.example.watery;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.watery.adapters.ShopAdapter;
import com.example.watery.model.ApiResponse;
import com.example.watery.model.BuyRequest;
import com.example.watery.model.BuyResponse;
import com.example.watery.model.SelectRequest;
import com.example.watery.model.ShopPlant;
import com.example.watery.network.ApiClient;
import com.example.watery.network.ApiService;
import com.example.watery.utils.SharedPrefsHelper;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ShopActivity extends AppCompatActivity implements ShopAdapter.OnPlantActionListener {

    private RecyclerView rvShop;
    private ProgressBar progressShop;
    private TextView tvBalance;
    private ImageView btnBack;

    private ShopAdapter adapter;
    private ApiService apiService;
    private int userId;
    private int currentBalance = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop);

        apiService = ApiClient.getApiService();
        userId = new SharedPrefsHelper(this).getUserId();

        initViews();
        setupRecyclerView();
        loadShop();
    }

    private void initViews() {
        rvShop = findViewById(R.id.rvShop);
        progressShop = findViewById(R.id.progressShop);
        tvBalance = findViewById(R.id.tvBalance);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new ShopAdapter(this, this);
        int spanCount = getResources().getConfiguration().screenWidthDp >= 600 ? 3
                : getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE ? 3
                : 2;
        rvShop.setLayoutManager(new GridLayoutManager(this, spanCount));
        rvShop.setAdapter(adapter);
    }

    private void loadShop() {
        progressShop.setVisibility(View.VISIBLE);

        apiService.getShopPlants(userId).enqueue(new Callback<List<ShopPlant>>() {
            @Override
            public void onResponse(Call<List<ShopPlant>> call, Response<List<ShopPlant>> response) {
                progressShop.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setPlants(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<ShopPlant>> call, Throwable t) {
                progressShop.setVisibility(View.GONE);
                Toast.makeText(ShopActivity.this,
                        getString(R.string.error_network), Toast.LENGTH_SHORT).show();
            }
        });

        apiService.getUserStatus(userId).enqueue(new Callback<com.example.watery.model.UserStatus>() {
            @Override
            public void onResponse(Call<com.example.watery.model.UserStatus> call,
                                   Response<com.example.watery.model.UserStatus> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentBalance = response.body().getCoinBalance();
                    tvBalance.setText(String.valueOf(currentBalance));
                }
            }

            @Override
            public void onFailure(Call<com.example.watery.model.UserStatus> call, Throwable t) {}
        });
    }

    @Override
    public void onBuy(ShopPlant plant, int position) {
        if (currentBalance < plant.getPrice()) {
            Toast.makeText(this, getString(R.string.not_enough_coins), Toast.LENGTH_SHORT).show();
            return;
        }

        apiService.buyPlant(new BuyRequest(userId, plant.getId())).enqueue(new Callback<BuyResponse>() {
            @Override
            public void onResponse(Call<BuyResponse> call, Response<BuyResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    currentBalance = response.body().getNewBalance();
                    tvBalance.setText(String.valueOf(currentBalance));

                    Toast.makeText(ShopActivity.this,
                            getString(R.string.purchase_success), Toast.LENGTH_SHORT).show();

                    loadShop();
                } else {
                    Toast.makeText(ShopActivity.this,
                            getString(R.string.not_enough_coins), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BuyResponse> call, Throwable t) {
                Toast.makeText(ShopActivity.this,
                        getString(R.string.error_network), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onSelect(ShopPlant plant, int position) {
        apiService.selectPlant(new SelectRequest(userId, plant.getUserPlantId()))
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            Toast.makeText(ShopActivity.this,
                                    getString(R.string.select_success), Toast.LENGTH_SHORT).show();
                            loadShop();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(ShopActivity.this,
                                getString(R.string.error_network), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
