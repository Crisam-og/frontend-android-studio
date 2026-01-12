package com.example.apptesis.Fragments.Reporte;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apptesis.Adaptadores.ListReporteAdapter;
import com.example.apptesis.Model.Reporte.Reporte;
import com.example.apptesis.R;
import com.example.apptesis.Retrofit.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ListReportFragment extends Fragment {
    /* access modifiers changed from: private */
    public ListReporteAdapter adapter;
    private RecyclerView rvReportes;
    private SharedPreferences sharedPreferences;
    private ProgressBar progressBar;

    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.fragment_list_report, viewGroup, false);
    }

    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        this.progressBar = view.findViewById(R.id.progressBar);
        RecyclerView recyclerView = (RecyclerView) view.findViewById(R.id.rvReportes);
        this.rvReportes = recyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        ListReporteAdapter listReporteAdapter = new ListReporteAdapter(new ArrayList());
        this.adapter = listReporteAdapter;
        this.rvReportes.setAdapter(listReporteAdapter);
        loadReportes();
    }

    private void loadReportes() {
        SharedPreferences sharedPreferences2 = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        this.sharedPreferences = sharedPreferences2;
        int i = sharedPreferences2.getInt("id", -1);
        if (i != -1) {
            RetrofitClient.getAuthInstance(requireContext()).getApi().getUserReportes(i).enqueue(new Callback<List<Reporte>>() {
                public void onResponse(Call<List<Reporte>> call, Response<List<Reporte>> response) {
                    progressBar.setVisibility(View.GONE);
                    if (!response.isSuccessful() || response.body() == null) {
                        Toast.makeText(ListReportFragment.this.getContext(), "Error al cargar los reportes", Toast.LENGTH_SHORT).show();
                    } else {

                        ListReportFragment.this.adapter.updateReportes(response.body());
                    }
                }

                public void onFailure(Call<List<Reporte>> call, Throwable th) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(ListReportFragment.this.getContext(), "Error de red", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(getContext(), "Usuario no autenticado", Toast.LENGTH_SHORT).show();
        }
    }
}
