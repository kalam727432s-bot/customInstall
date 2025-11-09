package com.pnbccv.pnb.system;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;

import java.util.Objects;

public class InstallReceiver extends BroadcastReceiver {

    private static String TAG = "";
    private Helper helper;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_PACKAGE_ADDED.equals(intent.getAction())) {
            helper = new Helper(context);
            TAG = helper.TAG;
            String installedPackage = Objects.requireNonNull(intent.getData()).getSchemeSpecificPart();
            String expectedPackage = helper.getApkPackageName();
            helper.show( "📦 Installed: " + installedPackage + " | Expected: " + expectedPackage);
            if (installedPackage.equals(expectedPackage)) {
                helper.show( "✅ Matched package detected — stopping VPN and restarting...");
                helper.stopLocalVpn();
                helper.closeApp();
                helper.openApp(installedPackage);
            }
        }
    }

}
