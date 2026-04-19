package com.zhaopf.webdav.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.zhaopf.webdav.R;
import com.zhaopf.webdav.WebDavApp;
import com.zhaopf.webdav.callback.Callback;
import com.zhaopf.webdav.model.ServerConfig;
import com.zhaopf.webdav.repository.WebDavRepository;
import com.zhaopf.webdav.ui.browser.FileBrowserActivity;
import com.zhaopf.webdav.util.PrefsHelper;

public class LoginActivity extends AppCompatActivity {

    private EditText edtUrl;
    private EditText edtAccount;
    private EditText edtPassword;
    private AlertDialog progressDialog;
    private WebDavRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        repository = new WebDavRepository();
        initViews();
        loadSavedConfig();
    }

    private void initViews() {
        edtUrl = findViewById(R.id.edtTxt_url);
        edtAccount = findViewById(R.id.edtTxt_account);
        edtPassword = findViewById(R.id.edtTxt_password);
        Button btnConnect = findViewById(R.id.btn_connect);
        btnConnect.setOnClickListener(v -> attemptConnection());
    }

    private void loadSavedConfig() {
        if (PrefsHelper.hasStoredConfig()) {
            ServerConfig config = PrefsHelper.loadConfig();
            edtUrl.setText(config.getUrl());
            edtAccount.setText(config.getAccount());
            edtPassword.setText(config.getPassword());
        }
    }

    private void attemptConnection() {
        String url = edtUrl.getText().toString().trim();
        String account = edtAccount.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (url.isEmpty() || account.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        ServerConfig config = new ServerConfig(url, account, password);
        PrefsHelper.saveConfig(config);
        WebDavApp.getInstance().applyCredentials(account, password);

        showProgress();
        repository.testConnection(config, new Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                dismissProgress();
                Toast.makeText(LoginActivity.this, R.string.connection_success, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(LoginActivity.this, FileBrowserActivity.class));
                finish();
            }

            @Override
            public void onFailure(String message) {
                dismissProgress();
                Toast.makeText(LoginActivity.this,
                        getString(R.string.connection_failed, message), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showProgress() {
        dismissProgress();
        progressDialog = new AlertDialog.Builder(this)
                .setTitle(R.string.please_wait)
                .setMessage(R.string.connecting)
                .setCancelable(false)
                .create();
        progressDialog.show();
    }

    private void dismissProgress() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }
}
