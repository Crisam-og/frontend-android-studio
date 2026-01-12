package com.example.apptesis;

import android.app.Application;
import android.util.Log;

public class MyApplication extends Application {

    private PerformanceMonitor performanceMonitor;

    @Override
    public void onCreate() {
        super.onCreate();

        // Inicializar el monitor de rendimiento
        performanceMonitor = PerformanceMonitor.getInstance(this);
        performanceMonitor.startMonitoring();

        Log.d("MyApplication", "Aplicación iniciada - Monitor de rendimiento activado");
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        if (performanceMonitor != null) {
            performanceMonitor.stopMonitoring();
        }
    }

    public PerformanceMonitor getPerformanceMonitor() {
        return performanceMonitor;
    }
}
