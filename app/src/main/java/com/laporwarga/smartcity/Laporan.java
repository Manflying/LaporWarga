package com.laporwarga.smartcity;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

// SAKLEK: Nama tabel diset jadi table_laporan
@Entity(tableName = "table_laporan")
public class Laporan implements Parcelable {

    @PrimaryKey(autoGenerate = true)
    private int id; // Ini kolom 'id' yang dicari sama Dao!

    private String koordinat;
    private String kategori;
    private String keterangan;
    private String imageUri;

    // Constructor Utama
    public Laporan(String koordinat, String kategori, String keterangan, String imageUri) {
        this.koordinat = koordinat;
        this.kategori = kategori;
        this.keterangan = keterangan;
        this.imageUri = imageUri;
    }

    // Getter dan Setter (Wajib ada buat Room DB)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKoordinat() { return koordinat; }
    public void setKoordinat(String koordinat) { this.koordinat = koordinat; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    // Implementasi Parcelable biar bisa dilempar antar Activity
    protected Laporan(Parcel in) {
        id = in.readInt();
        koordinat = in.readString();
        kategori = in.readString();
        keterangan = in.readString();
        imageUri = in.readString();
    }

    public static final Creator<Laporan> CREATOR = new Creator<Laporan>() {
        @Override
        public Laporan createFromParcel(Parcel in) {
            return new Laporan(in);
        }

        @Override
        public Laporan[] newArray(int size) {
            return new Laporan[size];
        }
    };

    @Override
    public int describeContents() { return 0; }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(koordinat);
        dest.writeString(kategori);
        dest.writeString(keterangan);
        dest.writeString(imageUri);
    }
}