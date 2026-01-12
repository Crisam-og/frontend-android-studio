package com.example.apptesis;


import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.apptesis.Fragments.Home.HomeFragment;
import com.example.apptesis.Model.Login.LoginRequest;
import com.example.apptesis.Model.Login.LoginResponse;
import com.example.apptesis.Retrofit.RetrofitClient;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends Activity {
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private TextView registerTextView;
    private SharedPreferences sharedPreferences;
    public ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailEditText = findViewById(R.id.useremail);
        passwordEditText = findViewById(R.id.userpassword);
        loginButton = findViewById(R.id.loginButton);
        registerTextView = findViewById(R.id.signupText);

        // Inicializa SharedPreferences
        sharedPreferences = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        sharedPreferences.edit().remove("access_token").apply();

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailEditText.getText().toString();
                String password = passwordEditText.getText().toString();
                progressDialog = new ProgressDialog(LoginActivity.this);
                progressDialog.setMessage("Espera un momento, estamos validando tus datos");
                progressDialog.setCancelable(false);
                progressDialog.show();
                login(email, password);
            }
        });
        registerTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Lógica para abrir la pantalla de registro
                Intent intent = new Intent(LoginActivity.this, RegistroUsuario.class);
                startActivity(intent);
            }
        });
    }

    private void login(String email, String password) {
        LoginRequest loginRequest = new LoginRequest(email, password);
        Call<LoginResponse> call = RetrofitClient
                .getInstance()
                .getApi()
                .login(loginRequest);

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful()) {
                    LoginResponse loginResponse = response.body();
                    // Guarda los tokens en SharedPreferences o en un lugar seguro
                    saveTokens(loginResponse);

                    Toast.makeText(LoginActivity.this, "Sesión exitosa", Toast.LENGTH_SHORT).show();

                    progressDialog.dismiss();

                    // Navega a la siguiente actividad
                    startMainActivity();
                    finish();
                }else{
                    try {
                        String string = response.errorBody().string();
                        Context context = LoginActivity.this;
                        Toast.makeText(context, "Error al iniciar sesion: " + string, Toast.LENGTH_LONG).show();
                        Log.e("API_ERROR", "Error body: " + string);
                        progressDialog.dismiss();
                        //Log.e("API_ERROR", "Token: " + response.body().getAccess());
                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(LoginActivity.this, "Error al acceder", Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                if(LoginActivity.this.progressDialog.isShowing()){
                    LoginActivity.this.progressDialog.dismiss();
                }
            }
        });
    }

    private void startMainActivity(){
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        String refreshToken = sharedPreferences.getString("refresh_token", null);
        String accessToken = sharedPreferences.getString("access_token", null);
        startActivity(intent);
        Log.d("LoginActivity", "Stored Refresh Token: " + refreshToken);
        Log.d("LoginActivity", "Stored Access Token: " + accessToken);
    }
    private void saveTokens(LoginResponse loginResponse) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("refresh_token", loginResponse.getRefresh());
        editor.putString("access_token", loginResponse.getAccess());
        editor.putInt("id", loginResponse.getId());
        editor.putString("nombre", loginResponse.getNombre());
        editor.putString("apellidos", loginResponse.getApellidos());
        editor.putString("email", loginResponse.getEmail());
        editor.putString("phone_number", loginResponse.getPhone_number());
        editor.putString("address", loginResponse.getAddress());
        editor.commit();  // Aplica los cambios de forma asincrónica

        // Log para ver los tokens
        Log.d("LoginActivity", "Refresh Token: " + loginResponse.getRefresh());
        Log.d("LoginActivity", "Access Token: " + loginResponse.getAccess());
        Log.d("LoginActivity", "id: " + loginResponse.getId());
        Log.d("LoginActivity", "Nombre: " + loginResponse.getNombre());
        Log.d("LoginActivity", "Apellidos: " + loginResponse.getApellidos());
        Log.d("LoginActivity", "Email: " + loginResponse.getEmail());
        Log.d("LoginActivity", "Phone Number: " + loginResponse.getPhone_number());
        Log.d("LoginActivity", "Address: " + loginResponse.getAddress());

    }
}
