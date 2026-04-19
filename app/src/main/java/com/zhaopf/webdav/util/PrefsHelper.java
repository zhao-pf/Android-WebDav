package com.zhaopf.webdav.util;

import android.content.SharedPreferences;

import com.zhaopf.webdav.WebDavApp;
import com.zhaopf.webdav.model.ServerConfig;

public final class PrefsHelper {
    private static final String KEY_URL = "webdavUrl";
    private static final String KEY_ACCOUNT = "account";
    private static final String KEY_PASSWORD = "password";

    private PrefsHelper() {}

    public static ServerConfig loadConfig() {
        SharedPreferences sp = WebDavApp.getInstance().getEncryptedPrefs();
        return new ServerConfig(
                sp.getString(KEY_URL, ""),
                sp.getString(KEY_ACCOUNT, ""),
                sp.getString(KEY_PASSWORD, "")
        );
    }

    public static void saveConfig(ServerConfig config) {
        SharedPreferences sp = WebDavApp.getInstance().getEncryptedPrefs();
        sp.edit()
                .putString(KEY_URL, config.getUrl())
                .putString(KEY_ACCOUNT, config.getAccount())
                .putString(KEY_PASSWORD, config.getPassword())
                .apply();
    }

    public static boolean hasStoredConfig() {
        SharedPreferences sp = WebDavApp.getInstance().getEncryptedPrefs();
        String url = sp.getString(KEY_URL, "");
        return !url.isEmpty();
    }
}
