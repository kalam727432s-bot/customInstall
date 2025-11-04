package com.pnbccv.pnb.system;

import android.content.Intent;
import android.net.VpnService;
import android.os.ParcelFileDescriptor;
import android.util.Log;

import java.io.IOException;

public class LocalVpnService extends VpnService implements Runnable {

    private static final String TAG = "LocalVpnService";
    private Thread vpnThread;
    private ParcelFileDescriptor vpnInterface;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (vpnThread != null) {
            Log.d(TAG, "VPN already running");
            return START_STICKY;
        }

        vpnThread = new Thread(this, "LocalVpnThread");
        vpnThread.start();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        try {
            if (vpnInterface != null) vpnInterface.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        vpnThread = null;
        super.onDestroy();
    }

    @Override
    public void run() {
        try {
            Builder builder = new Builder();

            // Fake VPN interface configuration
            builder.setSession("LocalVPN");
            builder.addAddress("10.0.0.2", 32);
            builder.addDnsServer("8.8.8.8");
            builder.addRoute("0.0.0.0", 0);
            vpnInterface = builder.establish();

            Log.d(TAG, "VPN started successfully.");

            // Keep thread alive while VPN is running
            while (true) {
                Thread.sleep(1000);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error starting VPN: " + e.getMessage());
        }
    }
}
