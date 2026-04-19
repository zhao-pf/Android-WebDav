package com.zhaopf.webdav.ui.browser;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.OpenableColumns;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.zhaopf.webdav.R;
import com.zhaopf.webdav.WebDavApp;
import com.zhaopf.webdav.adapter.FileListAdapter;
import com.zhaopf.webdav.adapter.OnFileItemClickListener;
import com.zhaopf.webdav.callback.Callback;
import com.zhaopf.webdav.model.ServerConfig;
import com.zhaopf.webdav.model.WebDavFile;
import com.zhaopf.webdav.repository.WebDavRepository;
import com.zhaopf.webdav.util.PrefsHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.List;

public class FileBrowserActivity extends AppCompatActivity implements OnFileItemClickListener {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private View emptyState;

    private FileListAdapter adapter;
    private WebDavRepository repository;
    private ServerConfig config;
    private String currentPath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_browser);

        repository = new WebDavRepository();
        config = PrefsHelper.loadConfig();
        WebDavApp.getInstance().applyCredentials(config.getAccount(), config.getPassword());

        initViews();
        refreshFileList();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recycler_files);
        swipeRefresh = findViewById(R.id.swipe_refresh);
        emptyState = findViewById(R.id.empty_state);

        adapter = new FileListAdapter(this);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        swipeRefresh.setOnRefreshListener(this::refreshFileList);
        findViewById(R.id.fab_upload).setOnClickListener(v -> openFilePicker());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_browser, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            navigateUp();
            return true;
        }
        if (item.getItemId() == R.id.action_create_folder) {
            showCreateFolderDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        navigateUp();
    }

    private void navigateUp() {
        if (currentPath.isEmpty()) {
            super.onBackPressed();
            return;
        }
        int lastSlash = currentPath.lastIndexOf('/');
        if (lastSlash <= 0) {
            currentPath = "";
        } else {
            currentPath = currentPath.substring(0, lastSlash);
        }
        refreshFileList();
    }

    private void refreshFileList() {
        swipeRefresh.setRefreshing(true);
        repository.listFiles(config, currentPath, new Callback<List<WebDavFile>>() {
            @Override
            public void onSuccess(List<WebDavFile> files) {
                swipeRefresh.setRefreshing(false);
                adapter.setFiles(files);
                emptyState.setVisibility(files.isEmpty() ? View.VISIBLE : View.GONE);
                recyclerView.setVisibility(files.isEmpty() ? View.GONE : View.VISIBLE);
                updateTitle();
            }

            @Override
            public void onFailure(String message) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(FileBrowserActivity.this,
                        getString(R.string.error_list_failed, message), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateTitle() {
        String display = currentPath.isEmpty() ? "/" : "/" + currentPath;
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(display);
        }
    }

    @Override
    public void onFileClick(WebDavFile file) {
        if (file.isDirectory()) {
            currentPath = file.getPath();
            if (currentPath.startsWith("/")) currentPath = currentPath.substring(1);
            if (currentPath.endsWith("/")) currentPath = currentPath.substring(0, currentPath.length() - 1);
            refreshFileList();
        } else {
            showFileOptionsDialog(file);
        }
    }

    @Override
    public void onFileLongClick(WebDavFile file) {
        showFileOptionsDialog(file);
    }

    private void showFileOptionsDialog(WebDavFile file) {
        String[] options = {getString(R.string.action_download), getString(R.string.action_delete), getString(R.string.action_rename)};
        new AlertDialog.Builder(this)
                .setTitle(file.getName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) downloadFile(file);
                    else if (which == 1) confirmDelete(file);
                    else if (which == 2) showRenameDialog(file);
                })
                .show();
    }

    private void downloadFile(WebDavFile file) {
        File destDir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (destDir == null) destDir = getFilesDir();
        File destFile = new File(destDir, file.getName());
        repository.downloadFile(config, file.getPath(), destFile, new Callback<File>() {
            @Override
            public void onSuccess(File result) {
                Toast.makeText(FileBrowserActivity.this,
                        getString(R.string.download_success, result.getAbsolutePath()), Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(String message) {
                Toast.makeText(FileBrowserActivity.this,
                        getString(R.string.error_download_failed, message), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmDelete(WebDavFile file) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(getString(R.string.confirm_delete_message, file.getName()))
                .setPositiveButton(R.string.action_delete, (d, w) -> {
                    repository.delete(config, file.getPath(), new Callback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            Toast.makeText(FileBrowserActivity.this, R.string.delete_success, Toast.LENGTH_SHORT).show();
                            refreshFileList();
                        }

                        @Override
                        public void onFailure(String message) {
                            Toast.makeText(FileBrowserActivity.this,
                                    getString(R.string.error_delete_failed, message), Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showRenameDialog(WebDavFile file) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_rename, null);
        EditText input = dialogView.findViewById(R.id.edt_new_name);
        input.setText(file.getName());

        new AlertDialog.Builder(this)
                .setTitle(R.string.rename_title)
                .setView(dialogView)
                .setPositiveButton(R.string.action_rename, (d, w) -> {
                    String newName = input.getText().toString().trim();
                    if (newName.isEmpty() || newName.equals(file.getName())) return;
                    String oldPath = file.getPath();
                    int lastSlash = oldPath.lastIndexOf('/');
                    String newPath = (lastSlash >= 0 ? oldPath.substring(0, lastSlash + 1) : "") + newName;
                    repository.move(config, oldPath, newPath, new Callback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            Toast.makeText(FileBrowserActivity.this, R.string.rename_success, Toast.LENGTH_SHORT).show();
                            refreshFileList();
                        }

                        @Override
                        public void onFailure(String message) {
                            Toast.makeText(FileBrowserActivity.this,
                                    getString(R.string.error_rename_failed, message), Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, 1000);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1000 && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) handlePickedFile(uri);
        }
    }

    private void handlePickedFile(Uri uri) {
        try {
            String fileName = queryFileName(uri);
            File tempFile = new File(getCacheDir(), fileName);
            tempFile.deleteOnExit();

            try (InputStream is = getContentResolver().openInputStream(uri);
                 FileOutputStream fos = new FileOutputStream(tempFile)) {
                if (is == null) return;
                byte[] buf = new byte[8192];
                int len;
                while ((len = is.read(buf)) != -1) {
                    fos.write(buf, 0, len);
                }
            }

            String remotePath = currentPath + (currentPath.isEmpty() ? "" : "/") + fileName;
            repository.uploadFile(config, remotePath, tempFile, new Callback<Boolean>() {
                @Override
                public void onSuccess(Boolean result) {
                    Toast.makeText(FileBrowserActivity.this, R.string.upload_success, Toast.LENGTH_SHORT).show();
                    tempFile.delete();
                    refreshFileList();
                }

                @Override
                public void onFailure(String message) {
                    Toast.makeText(FileBrowserActivity.this,
                            getString(R.string.error_upload_failed, message), Toast.LENGTH_LONG).show();
                    tempFile.delete();
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, R.string.error_file_pick, Toast.LENGTH_SHORT).show();
        }
    }

    private String queryFileName(Uri uri) {
        String name = "unknown";
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) name = cursor.getString(idx);
            }
        }
        return name;
    }

    private void showCreateFolderDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_create_folder, null);
        EditText input = dialogView.findViewById(R.id.edt_folder_name);

        new AlertDialog.Builder(this)
                .setTitle(R.string.create_folder_title)
                .setView(dialogView)
                .setPositiveButton(R.string.action_create, (d, w) -> {
                    String folderName = input.getText().toString().trim();
                    if (folderName.isEmpty()) return;
                    String remotePath = currentPath + (currentPath.isEmpty() ? "" : "/") + folderName + "/";
                    repository.createDirectory(config, remotePath, new Callback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            Toast.makeText(FileBrowserActivity.this, R.string.create_folder_success, Toast.LENGTH_SHORT).show();
                            refreshFileList();
                        }

                        @Override
                        public void onFailure(String message) {
                            Toast.makeText(FileBrowserActivity.this,
                                    getString(R.string.error_create_folder_failed, message), Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
