package com.zhaopf.webdav;

import android.app.Application;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;

import com.thegrizzlylabs.sardineandroid.Sardine;
import com.thegrizzlylabs.sardineandroid.impl.OkHttpSardine;

public class WebDavApp extends Application {

    private static WebDavApp instance;
    private Sardine sardine;
    private SharedPreferences encryptedPrefs;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        sardine = new OkHttpSardine();
        encryptedPrefs = createEncryptedPrefs();
    }

    public static WebDavApp getInstance() {
        return instance;
    }

    public Sardine getSardine() {
        return sardine;
    }

    public SharedPreferences getEncryptedPrefs() {
        return encryptedPrefs;
    }

    public void applyCredentials(String username, String password) {
        sardine.setCredentials(username, password);
    }

    private SharedPreferences createEncryptedPrefs() {
        try {
            String masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);
            return EncryptedSharedPreferences.create(
                    "config",
                    masterKeyAlias,
                    this,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            Log.e("WebDavApp", "Failed to create encrypted prefs", e);
            return getSharedPreferences("config_fallback", MODE_PRIVATE);
        }
    }
}
