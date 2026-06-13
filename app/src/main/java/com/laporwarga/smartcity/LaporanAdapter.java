package com.laporwarga.smartcity;

import android.util.Base64;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.laporwarga.smartcity.R;
import java.util.List;

public class LaporanAdapter extends RecyclerView.Adapter<LaporanAdapter.ViewHolder> {

    private List<Laporan> listLaporan;
    private OnItemClickListener listener;

    // Interface untuk mendeteksi klik pada baris list
    public interface OnItemClickListener {
        void onItemClick(Laporan laporan);
    }

    public LaporanAdapter(List<Laporan> listLaporan, OnItemClickListener listener) {
        this.listLaporan = listLaporan;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_laporan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Laporan laporan = listLaporan.get(position);
        holder.tvKategori.setText(laporan.getKategori());
        holder.tvKoordinat.setText("GPS: " + laporan.getKoordinat());
        holder.tvKeterangan.setText(laporan.getKeterangan());

        // FIX SAKLEK: Decode Base64 dari database biar foto nongol di list riwayat
        String base64String = laporan.getImageUri();
        if (base64String != null && !base64String.isEmpty()) {
            try {
                // Pengaman biar kalau dapet teks bukan Base64, dia ga bikin aplikasi Force Close
                byte[] decodedString = Base64.decode(base64String, Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                holder.imgFoto.setImageBitmap(decodedByte);
            } catch (Exception e) {
                e.printStackTrace();
                // Kalau gagal decode, pasang gambar default aja biar aplikasi tetep idup!
                holder.imgFoto.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            holder.imgFoto.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Event ketika item list diklik untuk pindah ke halaman Detail
        holder.itemView.setOnClickListener(v -> listener.onItemClick(laporan));
    }

    @Override
    public int getItemCount() {
        return listLaporan.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvKategori, tvKoordinat, tvKeterangan;
        ImageView imgFoto;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvKategori = itemView.findViewById(R.id.tv_item_kategori);
            tvKoordinat = itemView.findViewById(R.id.tv_item_koordinat);
            tvKeterangan = itemView.findViewById(R.id.tv_item_keterangan);
            imgFoto = itemView.findViewById(R.id.img_item_foto);
        }
    }
}