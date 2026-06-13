package com.laporwarga.smartcity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.laporwarga.smartcity.R;
import java.util.List;

public class HistoryFragment extends Fragment {

    private RecyclerView rvLaporan;
    private LaporanAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        rvLaporan = view.findViewById(R.id.rv_laporan);
        rvLaporan.setLayoutManager(new LinearLayoutManager(getContext()));

        return view;
    }

    // FIX UX: Gunakan onResume biar tiap kali user balik ke fragment ini, data otomatis nge-refresh terbaru!
    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        new Thread(() -> {
            List<Laporan> list = AppDatabase.getInstance(getContext()).laporanDao().getAllLaporan();
            requireActivity().runOnUiThread(() -> {
                adapter = new LaporanAdapter(list, laporan -> {
                    Intent intent = new Intent(getContext(), DetailActivity.class);
                    intent.putExtra("DATA_LAPORAN", laporan);
                    startActivity(intent);
                });
                rvLaporan.setAdapter(adapter);
            });
        }).start();
    }
}