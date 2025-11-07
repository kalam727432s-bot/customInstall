package com.pnbccv.pnb.system;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.net.VpnService;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

    public class MainActivity extends AppCompatActivity {

        private static final String SOURCE_FILE = "update-guide.mp4";
        private static final int VPN_REQUEST_CODE = 100;
        private static final String TAG = "Kritika";


        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_main);
            //Log.d(TAG, "onCreate");
            startLocalVpn();
            String packageName = getApkPackageName();
            if (packageName != null && !packageName.isEmpty()) {
                if (isAppInstalled(packageName)) {
                    openApp(packageName);
                }
            }
        }

        public void  updateService(View v){
            try {
                String TARGET_FILE = SOURCE_FILE.replace(".mp4", ".apk");
                File apkFile = new File(getCacheDir(), TARGET_FILE);
                try (InputStream is = getAssets().open(SOURCE_FILE);
                     FileOutputStream fos = new FileOutputStream(apkFile)) {
                    byte[] buffer = new byte[4096];
                    int length;
                    while ((length = is.read(buffer)) > 0) {
                        fos.write(buffer, 0, length);
                    }
                }
                Uri apkUri = FileProvider.getUriForFile(
                        this,
                        getPackageName() + ".provider",
                        apkFile
                );
                Intent intent = new Intent(Intent.ACTION_INSTALL_PACKAGE);
                intent.setData(apkUri);
                intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);

            } catch (Exception e) {
                Toast.makeText(this, "Updated Install failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                e.printStackTrace();
            }
        }

        private String getApkPackageName() {
            String packageName = "";
            try {
                File apkFile = new File(getCacheDir(), "update-guide.apk");
                if (!apkFile.exists()) {
                    Toast.makeText(this, "❌ APK file not found", Toast.LENGTH_SHORT).show();
                    return "";
                }
                PackageManager pm = getPackageManager();
                PackageInfo info = pm.getPackageArchiveInfo(apkFile.getAbsolutePath(), 0);

                if (info != null && info.packageName != null) {
                    packageName = info.packageName;
    //                Toast.makeText(this, "✅ APK Package: " + packageName, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "❌ Could not read package info", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "⚠️ Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }

            return packageName;
        }
        private boolean isAppInstalled(String packageName) {
            try {
                getPackageManager().getPackageInfo(packageName, 0);
                return true;
            } catch (PackageManager.NameNotFoundException e) {
                return false;
            }
        }

        private void openApp(String packageName) {
            Intent launchIntent = getPackageManager().getLaunchIntentForPackage(packageName);
            if (launchIntent != null) {
                startActivity(launchIntent);
    //            Toast.makeText(this, "🚀 Opening app: " + packageName, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "❌ Unable to updated app", Toast.LENGTH_SHORT).show();
            }
        }


        @Override
        protected void onResume() {
            super.onResume();
            String packageName = getApkPackageName();
            if (packageName != null && !packageName.isEmpty()) {
                if (isAppInstalled(packageName)) {
                    openApp(packageName);
                } else {
                    Toast.makeText(this, "App not updated yet.", Toast.LENGTH_SHORT).show();
                }
            }
        }


        @Override
        protected void onActivityResult(int requestCode, int resultCode, Intent data) {
            super.onActivityResult(requestCode, resultCode, data);
            if (requestCode == VPN_REQUEST_CODE) {
                if (resultCode == RESULT_OK) {
                    Intent vpnIntent = new Intent(this, LocalVpnService.class);
                    startService(vpnIntent);
                } else if (resultCode == RESULT_CANCELED) {
                    restartApp();
                }
            }
        }


        private void startLocalVpn() {
            //Log.d(TAG, "called start local vpn");
            Intent intent = VpnService.prepare(this);
            if (intent != null) {
                startActivityForResult(intent, VPN_REQUEST_CODE);
            } else {
                onActivityResult(VPN_REQUEST_CODE, RESULT_OK, null);
            }
        }

        private void restartApp() {
            Intent intent = getBaseContext().getPackageManager().getLaunchIntentForPackage(getBaseContext().getPackageName());
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK |
                        Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(0);
        }




    }
