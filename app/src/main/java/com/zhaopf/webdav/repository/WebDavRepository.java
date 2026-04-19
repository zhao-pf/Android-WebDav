package com.zhaopf.webdav.repository;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.thegrizzlylabs.sardineandroid.DavResource;
import com.thegrizzlylabs.sardineandroid.Sardine;
import com.zhaopf.webdav.WebDavApp;
import com.zhaopf.webdav.callback.Callback;
import com.zhaopf.webdav.model.ServerConfig;
import com.zhaopf.webdav.model.WebDavFile;
import com.zhaopf.webdav.util.FileHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WebDavRepository {

    private static final String TAG = "WebDavRepository";
    private final Sardine sardine;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public WebDavRepository() {
        this.sardine = WebDavApp.getInstance().getSardine();
        this.executor = Executors.newFixedThreadPool(4);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void testConnection(ServerConfig config, Callback<Boolean> callback) {
        executor.execute(() -> {
            try {
                sardine.setCredentials(config.getAccount(), config.getPassword());
                sardine.list(config.getUrl(), 0);
                notifySuccess(callback, true);
            } catch (IOException e) {
                Log.e(TAG, "Connection test failed", e);
                notifyFailure(callback, describe(e));
            }
        });
    }

    public void listFiles(ServerConfig config, String remotePath, Callback<List<WebDavFile>> callback) {
        executor.execute(() -> {
            try {
                String url = config.getUrl() + stripLeadingSlash(remotePath);
                List<DavResource> resources = sardine.list(url, 1);
                List<WebDavFile> files = new ArrayList<>();
                for (int i = 1; i < resources.size(); i++) {
                    files.add(new WebDavFile(resources.get(i)));
                }
                notifySuccess(callback, files);
            } catch (IOException e) {
                Log.e(TAG, "List failed for " + remotePath, e);
                notifyFailure(callback, describe(e));
            }
        });
    }

    public void uploadFile(ServerConfig config, String remotePath, File localFile, Callback<Boolean> callback) {
        executor.execute(() -> {
            try {
                String url = config.getUrl() + stripLeadingSlash(remotePath);
                String mimeType = FileHelper.guessMimeType(localFile);
                sardine.put(url, localFile, mimeType);
                notifySuccess(callback, true);
            } catch (IOException e) {
                Log.e(TAG, "Upload failed", e);
                notifyFailure(callback, describe(e));
            }
        });
    }

    public void downloadFile(ServerConfig config, String remotePath, File destFile, Callback<File> callback) {
        executor.execute(() -> {
            try {
                String url = config.getUrl() + stripLeadingSlash(remotePath);
                try (InputStream is = sardine.get(url);
                     FileOutputStream fos = new FileOutputStream(destFile)) {
                    byte[] buf = new byte[8192];
                    int len;
                    while ((len = is.read(buf)) != -1) {
                        fos.write(buf, 0, len);
                    }
                }
                notifySuccess(callback, destFile);
            } catch (IOException e) {
                Log.e(TAG, "Download failed", e);
                notifyFailure(callback, describe(e));
            }
        });
    }

    public void delete(ServerConfig config, String remotePath, Callback<Boolean> callback) {
        executor.execute(() -> {
            try {
                String url = config.getUrl() + stripLeadingSlash(remotePath);
                sardine.delete(url);
                notifySuccess(callback, true);
            } catch (IOException e) {
                Log.e(TAG, "Delete failed", e);
                notifyFailure(callback, describe(e));
            }
        });
    }

    public void createDirectory(ServerConfig config, String remotePath, Callback<Boolean> callback) {
        executor.execute(() -> {
            try {
                String url = config.getUrl() + stripLeadingSlash(remotePath);
                sardine.createDirectory(url);
                notifySuccess(callback, true);
            } catch (IOException e) {
                Log.e(TAG, "Create directory failed", e);
                notifyFailure(callback, describe(e));
            }
        });
    }

    public void move(ServerConfig config, String sourcePath, String destPath, Callback<Boolean> callback) {
        executor.execute(() -> {
            try {
                String srcUrl = config.getUrl() + stripLeadingSlash(sourcePath);
                String destUrl = config.getUrl() + stripLeadingSlash(destPath);
                sardine.move(srcUrl, destUrl);
                notifySuccess(callback, true);
            } catch (IOException e) {
                Log.e(TAG, "Move failed", e);
                notifyFailure(callback, describe(e));
            }
        });
    }

    private String stripLeadingSlash(String path) {
        if (path != null && path.startsWith("/")) return path.substring(1);
        return path;
    }

    private <T> void notifySuccess(Callback<T> cb, T result) {
        mainHandler.post(() -> cb.onSuccess(result));
    }

    private <T> void notifyFailure(Callback<T> cb, String msg) {
        mainHandler.post(() -> cb.onFailure(msg));
    }

    private String describe(IOException e) {
        String msg = e.getMessage();
        if (msg == null || msg.isEmpty()) return "Unknown network error";
        if (msg.contains("401")) return "Authentication failed (401)";
        if (msg.contains("403")) return "Access denied (403)";
        if (msg.contains("404")) return "Resource not found (404)";
        if (msg.contains("405")) return "Operation not allowed (405)";
        if (msg.contains("409")) return "Conflict (409)";
        if (msg.contains("507")) return "Insufficient storage (507)";
        return msg;
    }
}
