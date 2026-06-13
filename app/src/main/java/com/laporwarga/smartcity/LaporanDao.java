package com.laporwarga.smartcity;

import androidx.room.Dao;
import androidx.room.Delete; // Pastikan import ini otomatis masuk atau ketik manual
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface LaporanDao {

    @Query("SELECT * FROM table_laporan ORDER BY id DESC")
    List<Laporan> getAllLaporan();

    @Insert
    void insertLaporan(Laporan laporan);

    // FIX SAKLEK: Huruf D-nya harus kapital, Bolo!
    @Delete
    void deleteLaporan(Laporan laporan);
}