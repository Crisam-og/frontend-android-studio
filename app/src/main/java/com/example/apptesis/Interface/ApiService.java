package com.example.apptesis.Interface;

import com.example.apptesis.Model.Cliente.Cliente;
import com.example.apptesis.Model.Cliente.RegisterResponse;
import com.example.apptesis.Model.Distrito.DistritoResponse;
import com.example.apptesis.Model.Login.LoginRequest;
import com.example.apptesis.Model.Login.LoginResponse;
import com.example.apptesis.Model.Reporte.Reporte;
import com.example.apptesis.Model.Reporte.ReporteResponse;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiService {
    @GET("get/distrito/")
    Call<DistritoResponse> getDistritos();

    @GET("user-reportes/{userId}/")
    Call<List<Reporte>> getUserReportes(@Path("userId") int i);

    @POST("login/client")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    @POST("register/client/")
    Call<RegisterResponse> registerClient(@Body Cliente cliente);

    @POST("register/reporte/")
    @Multipart
    Call<ReporteResponse> registerReporte(@Part("cliente") RequestBody requestBody, @Part("distrito") RequestBody requestBody2, @Part MultipartBody.Part part, @Part("descripcion") RequestBody requestBody3, @Part("lat") RequestBody requestBody4, @Part("long") RequestBody requestBody5, @Part("direccion") RequestBody requestBody6);
}
