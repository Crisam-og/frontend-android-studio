package com.example.apptesis;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.widget.Toolbar;


import com.example.apptesis.Fragments.Help.HelpFragment;
import com.example.apptesis.Fragments.Home.HomeFragment;
import com.example.apptesis.Fragments.Reporte.ListReportFragment;
import com.google.android.material.navigation.NavigationView;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private ImageView imageView;
    private TextView nombreUser, correoUser;
    private SharedPreferences sharedPreferences;
    private static final int PERMISSION_REQUEST_ALL = 1;
    private PerformanceMonitor performanceMonitor;
    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        performanceMonitor = ((MyApplication) getApplication()).getPerformanceMonitor();
        solicitarPermisos();
        Toolbar toolbar = findViewById(R.id.toolbar); //Ignore red line errors
        setSupportActionBar(toolbar);

        sharedPreferences = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        Log.d("MainActivity", "Access token cargado: " + sharedPreferences.getString("access_token", "NO TOKEN"));


        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        View headerView = navigationView.getHeaderView(0);
        imageView = headerView.findViewById(R.id.imagenP);
        nombreUser = headerView.findViewById(R.id.username);
        correoUser = headerView.findViewById(R.id.correouser);



        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open_nav,
                R.string.close_nav);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new HomeFragment()).commit();
            navigationView.setCheckedItem(R.id.nav_home);
        }
        String userNombre = sharedPreferences.getString("nombre",null);
        String userApellidos = sharedPreferences.getString("apellidos",null);
        String userCorreo = sharedPreferences.getString("email",null);

        if(userNombre !=null && userCorreo !=null){
            nombreUser.setText(userNombre);
            correoUser.setText(userCorreo);
        }

    }
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.nav_home) {
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new HomeFragment()).commit();
        } else if (itemId == R.id.nav_report) {
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new ListReportFragment()).commit();
        } else if (itemId == R.id.nav_help) {
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new HelpFragment()).commit();
        }else if (itemId == R.id.nav_logout) {
            cerrarSesion();
            Toast.makeText(this, "Sesion Cerrada!", Toast.LENGTH_SHORT).show();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
    private void startLoginActivity() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
    private void cerrarSesion(){
        this.sharedPreferences.edit().clear().apply();
        startLoginActivity();
    }
    private void solicitarPermisos() {
        String[] strArr = {"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"};
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < 2; i++) {
            String str = strArr[i];
            if (ContextCompat.checkSelfPermission(this, str) != 0) {
                arrayList.add(str);
            }
        }
        if (!arrayList.isEmpty()) {
            ActivityCompat.requestPermissions(this, (String[]) arrayList.toArray(new String[0]), 1);
        }
    }
    // Agregar estos métodos al final de MainActivity:
    @Override
    protected void onResume() {
        super.onResume();
        if (performanceMonitor != null) {
            performanceMonitor.printCurrentStats();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (performanceMonitor != null && isFinishing()) {
            performanceMonitor.printSummary();
        }
    }
}
