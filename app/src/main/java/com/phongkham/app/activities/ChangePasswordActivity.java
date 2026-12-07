package com.phongkham.app.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.phongkham.app.R;
import com.phongkham.app.network.TcpClient;
import com.phongkham.app.utils.SessionManager;

public class ChangePasswordActivity extends AppCompatActivity {
    private ImageView btnBack;
    private EditText etCurrentPassword, etNewPassword, etConfirmNewPassword;
    private Button btnSavePassword;

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        sessionManager = new SessionManager(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmNewPassword = findViewById(R.id.etConfirmNewPassword);
        btnSavePassword = findViewById(R.id.btnSavePassword);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnSavePassword.setOnClickListener(v -> handleChangePassword());
    }

    private void handleChangePassword() {
        String currentPass = etCurrentPassword.getText().toString();
        String newPass = etNewPassword.getText().toString();
        String confirmPass = etConfirmNewPassword.getText().toString();

        if (currentPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ các trường!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPass.length() < 8 || newPass.length() > 128) {
            Toast.makeText(this, "Mật khẩu mới phải có từ 8 đến 128 ký tự.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPass.equals(confirmPass)) {
            Toast.makeText(this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
            return;
        }

        org.json.JSONObject data = new org.json.JSONObject();
        try {
            data.put("currentPassword", currentPass);
            data.put("password", newPass);
        } catch (org.json.JSONException e) {
            Toast.makeText(this, "Không thể gửi mật khẩu.", Toast.LENGTH_SHORT).show();
            return;
        }
        btnSavePassword.setEnabled(false);
        TcpClient.sendRequest("AUTH_CHANGE_PASSWORD", data, new TcpClient.ResponseCallback() {
            @Override
            public void onSuccess(org.json.JSONObject response) {
                sessionManager.logout();
                Toast.makeText(ChangePasswordActivity.this, "Đã đổi mật khẩu. Vui lòng đăng nhập lại.", Toast.LENGTH_LONG).show();
                android.content.Intent intent = new android.content.Intent(ChangePasswordActivity.this, AuthActivity.class);
                intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }

            @Override
            public void onError(String message) {
                btnSavePassword.setEnabled(true);
                Toast.makeText(ChangePasswordActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
