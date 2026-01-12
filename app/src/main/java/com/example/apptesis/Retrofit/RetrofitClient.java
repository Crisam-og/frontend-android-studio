package com.example.apptesis.Retrofit;


import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.apptesis.Interface.ApiService;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static final String BASE_URL = "https://cristhianog25.pythonanywhere.com/api/";
    private static RetrofitClient mInstance;
    private static RetrofitClient mAuthInstance;
    private final Retrofit retrofit;

    // Cliente sin autenticación (para login)
    private RetrofitClient() {
        retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    // Cliente con autenticación
    private RetrofitClient(Context context) {
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(chain -> {
            Request original = chain.request();
            Request.Builder requestBuilder = original.newBuilder();

            SharedPreferences preferences = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
            String token = preferences.getString("access_token", null);
            if (token != null) {
                requestBuilder.header("Authorization", "Bearer " + token);
            }

            Request request = requestBuilder.build();
            return chain.proceed(request);
        }).build();

        retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    // Para peticiones sin autenticación (login)
    public static synchronized RetrofitClient getInstance() {
        if (mInstance == null) {
            mInstance = new RetrofitClient();
        }
        return mInstance;
    }

    // Para peticiones autenticadas
    public static synchronized RetrofitClient getAuthInstance(Context context) {
        if (mAuthInstance == null) {
            mAuthInstance = new RetrofitClient(context);
        }
        return mAuthInstance;
    }

    public ApiService getApi() {
        return retrofit.create(ApiService.class);
    }
}
