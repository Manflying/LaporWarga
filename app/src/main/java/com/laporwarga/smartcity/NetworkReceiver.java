package com.laporwarga.smartcity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.widget.Toast;

public class NetworkReceiver extends BroadcastReceiver {

    // Interface untuk melempar status jaringan ke MainActivity
    public interface NetworkStateListener {
        void onNetworkChanged(boolean isConnected);
    }

    private NetworkStateListener listener;
    // Variabel statis untuk merekam status koneksi terakhir (Default: true/online)
    private static boolean wasConnected = true;

    public NetworkReceiver() {}

    public NetworkReceiver(NetworkStateListener listener) {
        this.listener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        boolean isConnected = activeNetwork != null && activeNetwork.isConnectedOrConnecting();

        // Lempar status terbaru ke MainActivity biar tombol sinkron otomatis
        if (listener != null) {
            listener.onNetworkChanged(isConnected);
        }

        // TAMPILKAN NOTIFIKASI RESPONSIF SESUAI KONDISI JARINGAN
        if (isConnected) {
            // JIKA SEBELUMNYA OFFLINE (wasConnected = false) DAN SEKARANG ONLINE kembali!
            if (!wasConnected) {
                Toast.makeText(context, "Jaringan Terhubung!", Toast.LENGTH_SHORT).show();
            }
            wasConnected = true; // Set status terakhir jadi online
        } else {
            // JIKA JARINGAN TIBA-TIBA PUTUS
            if (wasConnected) {
                Toast.makeText(context, "Jaringan Terputus!", Toast.LENGTH_LONG).show();
            }
            wasConnected = false; // Set status terakhir jadi offline
        }
    }
}