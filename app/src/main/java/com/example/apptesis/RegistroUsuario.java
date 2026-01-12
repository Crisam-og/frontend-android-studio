package com.example.apptesis;


import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.apptesis.Fragments.Home.HomeFragment;
import com.example.apptesis.Model.Cliente.Cliente;
import com.example.apptesis.Model.Cliente.RegisterResponse;
import com.example.apptesis.Retrofit.RetrofitClient;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistroUsuario extends Activity {
    private EditText editTextName, editTextApellidos, editTextUserName, editTextPassword, editTextPhone, editTextEmail, editTexDireccion;
    private Button buttonRegister;
    private TextView registerView;
    private ProgressDialog progressDialog;
    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_user);

        editTextName = findViewById(R.id.username);
        editTextApellidos = findViewById(R.id.apellidos);
        editTextUserName = findViewById(R.id.username2);
        editTextPhone = findViewById(R.id.phone);
        editTextEmail = findViewById(R.id.email);
        editTexDireccion = findViewById(R.id.address);
        editTextPassword = findViewById(R.id.password);
        buttonRegister = findViewById(R.id.registrarseButton);
        registerView = findViewById(R.id.signupTextRegistro);



        buttonRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registrarUsuario();
            }
        });
        registerView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startLogin();
            }
        });
    }

    private void registrarUsuario() {
        String nombre = editTextName.getText().toString().trim();
        String apellidos = editTextApellidos.getText().toString().trim();
        String username = editTextUserName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        String phone_number = editTextPhone.getText().toString().trim();
        String address = editTexDireccion.getText().toString().trim();

        if (nombre.isEmpty()) {
            this.editTextName.setError("Nombre requerido");
            this.editTextName.requestFocus();
        } else if (apellidos.isEmpty()) {
            this.editTextApellidos.setError("Apellidos requeridos");
            this.editTextApellidos.requestFocus();
        } else if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            this.editTextEmail.setError("Correo electrónico inválido");
            this.editTextEmail.requestFocus();
        } else if (!esContrasenaSegura(password)) {
            this.editTextPassword.setError("La contraseña debe tener al menos 8 caracteres, una letra mayúscula, una minúscula y un número");
            this.editTextPassword.requestFocus();
        } else if (phone_number.length() != 9) {
            this.editTextPhone.setError("Teléfono debe contener 9 dígitos");
            this.editTextPhone.requestFocus();
        } else if (address.isEmpty()) {
            this.editTexDireccion.setError("Dirección requerida");
            this.editTexDireccion.requestFocus();
        } else {
            RetrofitClient.getInstance().getApi().registerClient(new Cliente(nombre,apellidos,email, password, phone_number,address)).enqueue(new Callback<RegisterResponse>() {
                @Override
                public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                    if(response.isSuccessful()){
                        progressDialog = new ProgressDialog(RegistroUsuario.this);
                        progressDialog.setMessage("Guardando tus datos");
                        progressDialog.setCancelable(false);
                        progressDialog.show();

                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                progressDialog.dismiss();
                                Toast.makeText(RegistroUsuario.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                                startLogin();
                            }
                        }, 2000); // espera 2 segundos
                    } else {
                        try {
                            String string = response.errorBody().string();
                            Toast.makeText(RegistroUsuario.this, "Error al registrarse: " + string, Toast.LENGTH_LONG).show();
                            Log.e("API_ERROR", "Error body: " + string);
                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(RegistroUsuario.this, "Hubo un problema al registrar", Toast.LENGTH_LONG).show();
                        }
                    }

                }

                @Override
                public void onFailure(Call<RegisterResponse> call, Throwable t) {
                    Toast.makeText(RegistroUsuario.this, "No tienes conexión", Toast.LENGTH_SHORT).show();
                }
            });
        }


    }
    private void startLogin(){
        Intent intent = new Intent(RegistroUsuario.this, LoginActivity.class);
        startActivity(intent);
    }
    private boolean esContrasenaSegura(String password) {
        // Establecer los criterios de seguridad aquí
        // Por ejemplo, longitud mínima de 8 caracteres y al menos una letra mayúscula, una minúscula y un número
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$";
        return password.matches(regex);
    }
}
