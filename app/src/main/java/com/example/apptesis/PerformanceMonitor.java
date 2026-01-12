package com.example.apptesis;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import java.io.RandomAccessFile;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PerformanceMonitor {

    private static PerformanceMonitor instance;
    private Context context;
    private ActivityManager activityManager;
    private Handler handler;
    private Runnable monitoringRunnable;
    private boolean isMonitoring = false;

    // Configuración
    private static final long MONITORING_INTERVAL = 5000; // 5 segundos
    private static final String TAG = "PERF_MONITOR";

    // Estadísticas
    private List<PerformanceSnapshot> snapshots;
    private long appStartTime;

    // Clase interna para almacenar snapshots
    public static class PerformanceSnapshot {
        public long timestamp;
        public String time;
        public int memoryMB;
        public double cpuPercent;
        public String screenName;

        public PerformanceSnapshot(long timestamp, String time, int memoryMB,
                                   double cpuPercent, String screenName) {
            this.timestamp = timestamp;
            this.time = time;
            this.memoryMB = memoryMB;
            this.cpuPercent = cpuPercent;
            this.screenName = screenName;
        }
    }

    private PerformanceMonitor(Context context) {
        this.context = context.getApplicationContext();
        this.activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        this.handler = new Handler(Looper.getMainLooper());
        this.snapshots = new ArrayList<>();
        this.appStartTime = System.currentTimeMillis();
    }

    public static synchronized PerformanceMonitor getInstance(Context context) {
        if (instance == null) {
            instance = new PerformanceMonitor(context);
        }
        return instance;
    }

    public void startMonitoring() {
        if (isMonitoring) return;

        isMonitoring = true;
        Log.d(TAG, "========== MONITOREO INICIADO ==========");

        monitoringRunnable = new Runnable() {
            @Override
            public void run() {
                if (isMonitoring) {
                    captureSnapshot();
                    handler.postDelayed(this, MONITORING_INTERVAL);
                }
            }
        };

        handler.post(monitoringRunnable);
    }

    public void stopMonitoring() {
        isMonitoring = false;
        if (handler != null && monitoringRunnable != null) {
            handler.removeCallbacks(monitoringRunnable);
        }
        printSummary();
        Log.d(TAG, "========== MONITOREO DETENIDO ==========");
    }

    private void captureSnapshot() {
        try {
            long timestamp = System.currentTimeMillis();
            String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date(timestamp));

            // Obtener memoria
            int memoryMB = getCurrentMemoryMB();

            // Obtener CPU (simplificado para evitar bloqueos)
            double cpuPercent = getCurrentCpuUsage();

            // Nombre de pantalla actual
            String screenName = getCurrentScreenName();

            PerformanceSnapshot snapshot = new PerformanceSnapshot(
                    timestamp, time, memoryMB, cpuPercent, screenName
            );

            snapshots.add(snapshot);

            // Log del snapshot
            Log.d(TAG, String.format("⏱️  %s | 📱 %s | 💾 %d MB | 🔥 %.1f%% CPU",
                    time, screenName, memoryMB, cpuPercent));

            // Limpiar snapshots antiguos (mantener últimos 50)
            if (snapshots.size() > 50) {
                snapshots.remove(0);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error capturando snapshot: " + e.getMessage());
        }
    }

    private int getCurrentMemoryMB() {
        try {
            int pid = android.os.Process.myPid();
            Debug.MemoryInfo[] memoryInfo = activityManager.getProcessMemoryInfo(new int[]{pid});
            return memoryInfo[0].getTotalPss() / 1024; // KB a MB
        } catch (Exception e) {
            return 0;
        }
    }

    private double getCurrentCpuUsage() {
        try {
            RandomAccessFile reader = new RandomAccessFile("/proc/stat", "r");
            String load = reader.readLine();
            reader.close();

            String[] toks = load.split(" +");
            long idle = Long.parseLong(toks[4]);
            long cpu = Long.parseLong(toks[2]) + Long.parseLong(toks[3]) +
                    Long.parseLong(toks[5]) + Long.parseLong(toks[6]) +
                    Long.parseLong(toks[7]) + Long.parseLong(toks[8]);

            // Cálculo simplificado
            return ((cpu / (double)(cpu + idle)) * 100.0);
        } catch (Exception e) {
            return 0.0;
        }
    }

    private String getCurrentScreenName() {
        try {
            ActivityManager.RunningTaskInfo foregroundTaskInfo =
                    activityManager.getRunningTasks(1).get(0);
            String className = foregroundTaskInfo.topActivity.getClassName();

            // Simplificar el nombre
            if (className.contains("MainActivity")) return "MainActivity";
            if (className.contains("LoginActivity")) return "LoginActivity";
            if (className.contains("RegistroUsuario")) return "RegistroUsuario";

            return className.substring(className.lastIndexOf('.') + 1);
        } catch (Exception e) {
            return "Unknown";
        }
    }

    public void printSummary() {
        if (snapshots.isEmpty()) {
            Log.d(TAG, "No hay datos de rendimiento");
            return;
        }

        // Calcular estadísticas
        int totalSnapshots = snapshots.size();
        int minMemory = Integer.MAX_VALUE;
        int maxMemory = 0;
        long totalMemory = 0;
        double minCpu = Double.MAX_VALUE;
        double maxCpu = 0;
        double totalCpu = 0;

        for (PerformanceSnapshot s : snapshots) {
            minMemory = Math.min(minMemory, s.memoryMB);
            maxMemory = Math.max(maxMemory, s.memoryMB);
            totalMemory += s.memoryMB;

            minCpu = Math.min(minCpu, s.cpuPercent);
            maxCpu = Math.max(maxCpu, s.cpuPercent);
            totalCpu += s.cpuPercent;
        }

        int avgMemory = (int)(totalMemory / totalSnapshots);
        double avgCpu = totalCpu / totalSnapshots;

        long totalTime = System.currentTimeMillis() - appStartTime;
        long minutes = totalTime / 60000;
        long seconds = (totalTime % 60000) / 1000;

        Log.d(TAG, "");
        Log.d(TAG, "╔════════════════════════════════════════════════╗");
        Log.d(TAG, "║       RESUMEN DE RENDIMIENTO DE LA APP        ║");
        Log.d(TAG, "╠════════════════════════════════════════════════╣");
        Log.d(TAG, String.format("║ ⏱️  Tiempo total: %d min %d seg                ", minutes, seconds));
        Log.d(TAG, String.format("║ 📊 Mediciones: %d                              ", totalSnapshots));
        Log.d(TAG, "╠════════════════════════════════════════════════╣");
        Log.d(TAG, "║              MEMORIA RAM (MB)                  ║");
        Log.d(TAG, String.format("║ 📊 Promedio: %d MB                            ", avgMemory));
        Log.d(TAG, String.format("║ 📉 Mínimo: %d MB                              ", minMemory));
        Log.d(TAG, String.format("║ 📈 Máximo: %d MB                              ", maxMemory));
        Log.d(TAG, "╠════════════════════════════════════════════════╣");
        Log.d(TAG, "║                USO DE CPU (%)                  ║");
        Log.d(TAG, String.format("║ 📊 Promedio: %.2f%%                           ", avgCpu));
        Log.d(TAG, String.format("║ 📉 Mínimo: %.2f%%                             ", minCpu));
        Log.d(TAG, String.format("║ 📈 Máximo: %.2f%%                             ", maxCpu));
        Log.d(TAG, "╚════════════════════════════════════════════════╝");
        Log.d(TAG, "");
    }

    public void printCurrentStats() {
        if (snapshots.isEmpty()) return;

        PerformanceSnapshot latest = snapshots.get(snapshots.size() - 1);
        Log.d(TAG, "═══════════════════════════════════════════");
        Log.d(TAG, "          ESTADÍSTICAS ACTUALES");
        Log.d(TAG, "═══════════════════════════════════════════");
        Log.d(TAG, "Pantalla: " + latest.screenName);
        Log.d(TAG, "Memoria: " + latest.memoryMB + " MB");
        Log.d(TAG, "CPU: " + String.format("%.2f", latest.cpuPercent) + "%");
        Log.d(TAG, "Hora: " + latest.time);
        Log.d(TAG, "═══════════════════════════════════════════");
    }

    public List<PerformanceSnapshot> getSnapshots() {
        return new ArrayList<>(snapshots);
    }

    public PerformanceSnapshot getLatestSnapshot() {
        if (snapshots.isEmpty()) return null;
        return snapshots.get(snapshots.size() - 1);
    }
}
