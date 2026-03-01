package com.example.watery.network;

import com.example.watery.model.ApiResponse;
import com.example.watery.model.BuyRequest;
import com.example.watery.model.BuyResponse;
import com.example.watery.model.LoginRequest;
import com.example.watery.model.LoginResponse;
import com.example.watery.model.SelectRequest;
import com.example.watery.model.ShopPlant;
import com.example.watery.model.UserStatus;
import com.example.watery.model.WaterLog;
import com.example.watery.model.WaterRequest;
import com.example.watery.model.WaterResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @POST("register")
    Call<LoginResponse> register(@Body LoginRequest request);

    @POST("login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @GET("user/{id}/status")
    Call<UserStatus> getUserStatus(@Path("id") int userId);

    @POST("water")
    Call<WaterResponse> addWater(@Body WaterRequest request);

    @GET("shop/plants")
    Call<List<ShopPlant>> getShopPlants(@Query("user_id") int userId);

    @POST("shop/buy")
    Call<BuyResponse> buyPlant(@Body BuyRequest request);

    @POST("shop/select")
    Call<ApiResponse> selectPlant(@Body SelectRequest request);

    @GET("logs")
    Call<List<WaterLog>> getLogs(@Query("user_id") int userId);
}
