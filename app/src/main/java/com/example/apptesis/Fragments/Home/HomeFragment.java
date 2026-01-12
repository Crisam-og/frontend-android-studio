package com.example.apptesis.Fragments.Home;
import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.apptesis.Fragments.Reporte.ListReportFragment;
import com.example.apptesis.Model.Distrito.Distrito;
import com.example.apptesis.Model.Distrito.DistritoResponse;
import com.example.apptesis.Model.Reporte.ReporteResponse;
import com.example.apptesis.R;
import com.example.apptesis.Retrofit.RetrofitClient;
import com.google.android.gms.common.util.IOUtils;
import com.google.android.gms.location.DeviceOrientationRequest;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
// Librerias para evaluar el rendimiento
import android.app.ActivityManager;
import android.os.Debug;
import java.io.RandomAccessFile;
import java.io.IOException;

public class HomeFragment extends Fragment {
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;
    private static final int CAMERA_REQUEST = 1888;
    public static final int REQUEST_CODE = 1;
    private Button btnAbrirCamera;
    private Button buttonEnviar;
    /* access modifiers changed from: private */
    public List<Distrito> distritos;
    private EditText editTexDireccionReferencial;
    private EditText editTextDescripcion;
    /* access modifiers changed from: private */
    public EditText editTextLatitud;
    /* access modifiers changed from: private */
    public EditText editTextLongitud;
    /* access modifiers changed from: private */
    public boolean fotoTomada = false;
    private ImageView imgCapture;
    private File photoFile;
    /* access modifiers changed from: private */
    public ProgressDialog progressDialog;
    private SharedPreferences sharedPreferences;
    /* access modifiers changed from: private */
    public Spinner spDistrito;
    // Variables para evaluar metricas
    private long startTime;
    private long endTime;
    private ActivityManager activityManager;
    private Debug.MemoryInfo memoryInfoStart;
    private Debug.MemoryInfo memoryInfoEnd;

    /* access modifiers changed from: private */
    public boolean estaDentroDeJoseLeonardoOrtiz(double d, double d2) {
        return d >= -6.7583d && d <= -6.7383d && d2 >= -79.845d && d2 <= -79.825d;
    }

    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.fragment_home, viewGroup, false);
        activityManager = (ActivityManager) requireActivity().getSystemService(Context.ACTIVITY_SERVICE);
        sharedPreferences = getActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        editTextDescripcion = (EditText) inflate.findViewById(R.id.txtDescripcion);
        editTexDireccionReferencial = (EditText) inflate.findViewById(R.id.txtDireccionReferencial);
        editTextLatitud = (EditText) inflate.findViewById(R.id.txtLatitud);
        editTextLongitud = (EditText) inflate.findViewById(R.id.txtLongitud);
        imgCapture = (ImageView) inflate.findViewById(R.id.imgCaptured);
        spDistrito = (Spinner) inflate.findViewById(R.id.spinnerDistrito);
        buttonEnviar = (Button) inflate.findViewById(R.id.btnEnviar);
        btnAbrirCamera = (Button) inflate.findViewById(R.id.btnOpenCamera);
        getDistrito();
        btnAbrirCamera.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                boolean unused = HomeFragment.this.fotoTomada = false;
                HomeFragment.this.openCamera();
            }
        });
        buttonEnviar.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                HomeFragment.this.enviarReporte();
            }
        });
        return inflate;
    }

    // Metodo auxiliar para obtener información de memoria
    private Debug.MemoryInfo getMemoryInfo() {
        int pid = android.os.Process.myPid();
        Debug.MemoryInfo[] memoryInfoArray = activityManager.getProcessMemoryInfo(new int[]{pid});
        return memoryInfoArray[0];
    }

    // Método auxiliar para obtener uso de CPU
    private double getCpuUsage() {
        try {
            RandomAccessFile reader = new RandomAccessFile("/proc/stat", "r");
            String load = reader.readLine();
            reader.close();

            String[] toks = load.split(" +");
            long idle1 = Long.parseLong(toks[4]);
            long cpu1 = Long.parseLong(toks[2]) + Long.parseLong(toks[3]) +
                    Long.parseLong(toks[5]) + Long.parseLong(toks[6]) +
                    Long.parseLong(toks[7]) + Long.parseLong(toks[8]);

            try {
                Thread.sleep(360);
            } catch (Exception e) {
                e.printStackTrace();
            }

            reader = new RandomAccessFile("/proc/stat", "r");
            load = reader.readLine();
            reader.close();

            toks = load.split(" +");
            long idle2 = Long.parseLong(toks[4]);
            long cpu2 = Long.parseLong(toks[2]) + Long.parseLong(toks[3]) +
                    Long.parseLong(toks[5]) + Long.parseLong(toks[6]) +
                    Long.parseLong(toks[7]) + Long.parseLong(toks[8]);

            return (double)(cpu2 - cpu1) / ((cpu2 + idle2) - (cpu1 + idle1)) * 100.0;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    // Metodo para mostrar métricas de rendimiento
    private void mostrarMetricasRendimiento() {
        long tiempoTotal = endTime - startTime;

        // Calcular diferencias de memoria
        int memoriaInicialMB = memoryInfoStart.getTotalPss() / 1024; // KB a MB
        int memoriaFinalMB = memoryInfoEnd.getTotalPss() / 1024;
        int memoriaUsadaMB = memoriaFinalMB - memoriaInicialMB;

        // Log detallado de métricas
        Log.d("PERFORMANCE", "========== MÉTRICAS DE RENDIMIENTO ==========");
        Log.d("PERFORMANCE", "Tiempo total de ejecución: " + tiempoTotal + " ms");
        Log.d("PERFORMANCE", "Tiempo en segundos: " + (tiempoTotal / 1000.0) + " s");
        Log.d("PERFORMANCE", "---------------------------------------------");
        Log.d("PERFORMANCE", "Memoria inicial (PSS): " + memoriaInicialMB + " MB");
        Log.d("PERFORMANCE", "Memoria final (PSS): " + memoriaFinalMB + " MB");
        Log.d("PERFORMANCE", "Memoria consumida: " + memoriaUsadaMB + " MB");
        Log.d("PERFORMANCE", "---------------------------------------------");
        Log.d("PERFORMANCE", "Memoria privada sucia inicial: " + (memoryInfoStart.getTotalPrivateDirty() / 1024) + " MB");
        Log.d("PERFORMANCE", "Memoria privada sucia final: " + (memoryInfoEnd.getTotalPrivateDirty() / 1024) + " MB");
        Log.d("PERFORMANCE", "=============================================");

        // Obtener información de CPU (esto es aproximado)
        double cpuUsage = getCpuUsage();
        Log.d("PERFORMANCE", "Uso aproximado de CPU: " + String.format("%.2f", cpuUsage) + "%");

        // Mostrar resumen en Toast (opcional)
        String resumen = String.format("Tiempo: %.2f s\nMemoria: %d MB",
                tiempoTotal / 1000.0,
                memoriaUsadaMB);
        Toast.makeText(requireContext(), resumen, Toast.LENGTH_LONG).show();
    }

    /* access modifiers changed from: private */
    public void enviarReporte() {
        // Iniciar medición de tiempo
        startTime = System.currentTimeMillis();

        // Capturar estado inicial de memoria
        memoryInfoStart = getMemoryInfo();

        Log.d("PERFORMANCE", "Iniciando envío de reporte...");

        obtenerCoordenada();
    }

    /* access modifiers changed from: private */
    public void openCamera() {
        if (Build.VERSION.SDK_INT < 23) {
            launchCamera();
        } else if (ContextCompat.checkSelfPermission(requireContext(), "android.permission.CAMERA") != 0) {
            requestPermissions(new String[]{"android.permission.CAMERA"}, 100);
        } else {
            launchCamera();
        }
    }

    private void launchCamera() {
        Uri uri;
        Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
        if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
            try {
                File createImageFile = createImageFile();
                this.photoFile = createImageFile;
                if (createImageFile != null) {
                    if (Build.VERSION.SDK_INT >= 24) {
                        uri = FileProvider.getUriForFile(requireContext(), "com.example.apptesis.fileprovider", this.photoFile);
                    } else {
                        uri = Uri.fromFile(this.photoFile);
                    }
                    intent.putExtra("output", uri);
                    startActivityForResult(intent, CAMERA_REQUEST);
                }
            } catch (IOException unused) {
                Toast.makeText(requireContext(), "Error al crear el archivo de imagen", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private File createImageFile() throws IOException {
        String format = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        return File.createTempFile("JPEG_" + format + "_", ".jpg", getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES));
    }

    private void getDistrito() {
        RetrofitClient.getAuthInstance(requireContext())
                .getApi()
                .getDistritos()
                .enqueue(new Callback<DistritoResponse>() {
                    @Override
                    public void onResponse(Call<DistritoResponse> call, Response<DistritoResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            distritos = response.body().getData();

                            ArrayList<String> arrayList = new ArrayList<>();
                            arrayList.add("----Select----");
                            for (Distrito d : distritos) {
                                arrayList.add(d.getNombre_distrito());
                            }

                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    requireActivity(),
                                    android.R.layout.simple_spinner_item,
                                    arrayList
                            );
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spDistrito.setAdapter(adapter);
                        } else {
                            Log.e("API_ERROR", "Código: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<DistritoResponse> call, Throwable t) {
                        Log.e("API_ERROR", "Fallo: " + t.getMessage());
                    }
                });
    }

    private void obtenerCoordenada() {
        LocationManager locationManager = (LocationManager) requireActivity().getSystemService(Context.LOCATION_SERVICE);
        boolean isProviderEnabled = locationManager.isProviderEnabled("gps");
        boolean isProviderEnabled2 = locationManager.isProviderEnabled("network");
        if (isProviderEnabled || isProviderEnabled2) {
            ProgressDialog progressDialog2 = new ProgressDialog(requireContext());
            this.progressDialog = progressDialog2;
            progressDialog2.setMessage("Obteniendo tu ubicación...");
            this.progressDialog.setCancelable(false);
            this.progressDialog.show();
            try {
                LocationRequest create = LocationRequest.create();
                create.setInterval(DeviceOrientationRequest.OUTPUT_PERIOD_MEDIUM);
                create.setFastestInterval(3000);
                create.setPriority(100);
                if (ActivityCompat.checkSelfPermission(requireActivity(), "android.permission.ACCESS_FINE_LOCATION") == 0) {
                    LocationServices.getFusedLocationProviderClient((Activity) requireActivity()).requestLocationUpdates(create, (LocationCallback) new LocationCallback() {
                        public void onLocationResult(LocationResult locationResult) {
                            super.onLocationResult(locationResult);
                            LocationServices.getFusedLocationProviderClient((Activity) HomeFragment.this.requireActivity()).removeLocationUpdates((LocationCallback) this);
                            if (locationResult == null || locationResult.getLocations().size() <= 0) {
                                HomeFragment.this.requireActivity().runOnUiThread(() -> {
                                    Toast.makeText(HomeFragment.this.requireContext(), "No se pudo obtener la ubicación", Toast.LENGTH_SHORT).show();
                                });
                                if (HomeFragment.this.progressDialog.isShowing()) {
                                    HomeFragment.this.progressDialog.dismiss();
                                    return;
                                }
                                return;
                            }
                            int size = locationResult.getLocations().size() - 1;
                            double latitude = locationResult.getLocations().get(size).getLatitude();
                            double longitude = locationResult.getLocations().get(size).getLongitude();
                            HomeFragment.this.editTextLatitud.setText(String.valueOf(latitude));
                            HomeFragment.this.editTextLongitud.setText(String.valueOf(longitude));
                            Log.d("HomeFragment", "Latitud: " + latitude);
                            Log.d("HomeFragment", "Longitud: " + longitude);
                            if (HomeFragment.this.estaDentroDeJoseLeonardoOrtiz(latitude, longitude)) {

                                HomeFragment.this.progressDialog.setMessage("Enviando datos...");
                                HomeFragment.this.validandoDatosReporte();
                                return;
                            }
                            Toast.makeText(HomeFragment.this.requireContext(), "No estás dentro del rango de José Leonardo Ortiz", Toast.LENGTH_LONG).show();
                            if (HomeFragment.this.progressDialog.isShowing()) {
                                HomeFragment.this.progressDialog.dismiss();
                            }
                        }
                    }, Looper.getMainLooper());
                }
            } catch (Exception e) {
                PrintStream printStream = System.out;
                printStream.println("Error es :" + e);
                if (this.progressDialog.isShowing()) {
                    this.progressDialog.dismiss();
                }
            }
        } else {
            showPermissionUbicacion();
        }
    }

    private void showPermissionUbicacion() {
        new AlertDialog.Builder(requireContext()).setTitle("Servicios de ubicación desactivados").setMessage("Por favor, activa los servicios de ubicación para continuar.").setPositiveButton("Configurar", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialogInterface, int i) {
                HomeFragment.this.startActivity(new Intent("android.settings.LOCATION_SOURCE_SETTINGS"));
            }
        }).setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        }).show();
    }

    /* access modifiers changed from: private */
    public void validandoDatosReporte() {
        MultipartBody.Part part = null;
        Uri uri;
        SharedPreferences sharedPreferences2 = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        this.sharedPreferences = sharedPreferences2;
        int userId = sharedPreferences2.getInt("id", -1);
        String latitud = this.editTextLatitud.getText().toString();
        String longitud = this.editTextLongitud.getText().toString();
        String descripcion = this.editTextDescripcion.getText().toString();
        String direccion = this.editTexDireccionReferencial.getText().toString();
        if (!this.fotoTomada) {
            Toast.makeText(requireContext(), "Por favor tome una imagen", Toast.LENGTH_SHORT).show();
            this.progressDialog.dismiss();
        } else if (direccion.isEmpty()) {
            Toast.makeText(requireContext(), "Ingrese una ubicación referencial", Toast.LENGTH_SHORT).show();
            this.progressDialog.dismiss();
        } else if (latitud.isEmpty() || longitud.isEmpty()) {
            Toast.makeText(requireContext(), "Ubicación no disponible. Por favor, intentelo de nuevo.", Toast.LENGTH_SHORT).show();
            this.progressDialog.dismiss();
        } else {
            int selectedItemPosition = this.spDistrito.getSelectedItemPosition();
            if (selectedItemPosition == 0) {
                Toast.makeText(getContext(), "Por favor, seleccione un distrito", Toast.LENGTH_SHORT).show();
                this.progressDialog.dismiss();
                return;
            }
            int distritoId = this.distritos.get(selectedItemPosition - 1).getId();
            Log.d("Distrito", "Select Distrito id: " + distritoId);
            File file = this.photoFile;
            if (file != null && file.exists()) {
                try {
                    if (Build.VERSION.SDK_INT >= 24) {
                        uri = FileProvider.getUriForFile(requireContext(), "com.example.apptesis.fileprovider", this.photoFile);
                    } else {
                        uri = Uri.fromFile(this.photoFile);
                    }
                    String type = requireContext().getContentResolver().getType(uri);
                    if (type == null) {
                        type = "image/*";
                    }
                    part = MultipartBody.Part.createFormData("imagen", this.photoFile.getName(), RequestBody.create(MediaType.parse(type), this.photoFile));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                RequestBody clienteBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(userId));
                RequestBody distritoBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(distritoId));
                RequestBody descripcionBody = RequestBody.create(MediaType.parse("text/plain"), descripcion);
                RequestBody latBody = RequestBody.create(MediaType.parse("text/plain"), latitud);
                RequestBody longBody = RequestBody.create(MediaType.parse("text/plain"), longitud);
                RequestBody direccionBody = RequestBody.create(MediaType.parse("text/plain"), direccion);
                RetrofitClient.getAuthInstance(requireContext()).getApi().registerReporte(clienteBody, distritoBody, part, descripcionBody, latBody, longBody, direccionBody).enqueue(new Callback<ReporteResponse>() {
                    public void onResponse(Call<ReporteResponse> call, Response<ReporteResponse> response) {
                        // Finalizar medición de tiempo
                        endTime = System.currentTimeMillis();

                        // Capturar estado final de memoria
                        memoryInfoEnd = getMemoryInfo();

                        // Mostrar métricas
                        mostrarMetricasRendimiento();
                        if (response.isSuccessful()) {
                            Toast.makeText(HomeFragment.this.getContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                            HomeFragment.this.limpiarCasillas();
                            if (HomeFragment.this.progressDialog.isShowing()) {
                                HomeFragment.this.progressDialog.dismiss();
                            }
                            HomeFragment.this.successReportSave();
                            return;
                        }else{
                            try {
                                String string = response.errorBody().string();
                                Context context = HomeFragment.this.getContext();
                                Toast.makeText(context, "Error al enviar el reporte: " + string, Toast.LENGTH_LONG).show();
                                Log.e("API_ERROR", "Error body: " + string);
                            } catch (IOException e) {
                                e.printStackTrace();
                                Toast.makeText(HomeFragment.this.getContext(), "Error al enviar el reporte", Toast.LENGTH_LONG).show();
                            }
                        }

                    }

                    public void onFailure(Call<ReporteResponse> call, Throwable th) {
                        // Finalizar medición incluso en caso de error
                        endTime = System.currentTimeMillis();
                        memoryInfoEnd = getMemoryInfo();

                        Log.e("PERFORMANCE", "Error en el envío - Tiempo transcurrido: " +
                                (endTime - startTime) + " ms");

                        Toast.makeText(HomeFragment.this.getContext(),
                                "Error de red",
                                Toast.LENGTH_SHORT).show();

                        if (HomeFragment.this.progressDialog.isShowing()) {
                            HomeFragment.this.progressDialog.dismiss();
                        }
                    }
                });
            }

        }
    }

    /* access modifiers changed from: private */
    public void limpiarCasillas() {
        this.editTextDescripcion.setText("");
        this.editTexDireccionReferencial.setText("");
        this.editTextLatitud.setText("");
        this.editTextLongitud.setText("");
        this.imgCapture.setImageDrawable((Drawable) null);
        this.fotoTomada = false;
        Spinner spinner = this.spDistrito;
        if (spinner != null) {
            spinner.setSelection(0);
        }
    }

    /* access modifiers changed from: private */
    public void successReportSave() {
        ListReportFragment listReportFragment = new ListReportFragment();
        FragmentTransaction beginTransaction = requireActivity().getSupportFragmentManager().beginTransaction();
        beginTransaction.replace(R.id.fragment_container, listReportFragment);
        beginTransaction.addToBackStack((String) null);
        beginTransaction.commit();
    }

    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (iArr.length <= 0) {
            return;
        }
        if (i != 1) {
            if (i == 100) {
                if (iArr[0] == 0) {
                    launchCamera();
                    return;
                }
                Toast.makeText(requireContext(), "Se requiere permiso de cámara para tomar fotos", Toast.LENGTH_LONG).show();
                showPermissionExplanationDialog();
            }
        } else if (iArr[0] == 0) {
            obtenerCoordenada();
        } else {
            Toast.makeText(requireContext(), "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show();
            showPermissionUbicacion();
        }
    }

    private void showPermissionExplanationDialog() {
        new AlertDialog.Builder(requireContext()).setTitle("Permiso de cámara requerido").setMessage("Esta aplicación necesita acceso a la cámara para tomar fotos. Por favor, conceda el permiso en la configuración de la aplicación.").setPositiveButton("Ir a Configuración", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialogInterface, int i) {
                Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
                intent.setData(Uri.fromParts("package", HomeFragment.this.requireActivity().getPackageName(), (String) null));
                HomeFragment.this.startActivity(intent);
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    public void onActivityResult(int i, int i2, Intent intent) {
        Uri uri;
        super.onActivityResult(i, i2, intent);
        if (i == CAMERA_REQUEST && i2 == -1 && this.photoFile != null) {
            if (Build.VERSION.SDK_INT >= 24) {
                uri = FileProvider.getUriForFile(requireContext(), "com.example.apptesis.fileprovider", this.photoFile);
                this.fotoTomada = true;
            } else {
                uri = Uri.fromFile(this.photoFile);
            }
            //this.imgCapture.setImageURI(uri);
            this.imgCapture.setScaleType(ImageView.ScaleType.CENTER_CROP);
            this.imgCapture.setImageURI(uri);
        }
    }
}
