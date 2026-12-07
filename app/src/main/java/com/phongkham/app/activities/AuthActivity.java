package com.phongkham.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.phongkham.app.R;
import com.phongkham.app.activities.admin.AdminMainActivity;
import com.phongkham.app.activities.doctor.DoctorMainActivity;
import com.phongkham.app.activities.patient.PatientMainActivity;
import com.phongkham.app.activities.staff.StaffMainActivity;
import com.phongkham.app.models.User;
import com.phongkham.app.network.TcpClient;
import com.phongkham.app.utils.SessionManager;

import org.json.JSONObject;

public class AuthActivity extends AppCompatActivity {
    private boolean isLoginMode = true;
    private SessionManager sessionManager;

    private TextView tvAuthTitle, tvAuthSubtitle, tvForgotPassword, tvSwitchAuthMode;
    private LinearLayout layoutFullName;
    private EditText etFullName, etAccount, etPassword;
    private EditText etRegisterPhone, etAddress, etEmergencyContact;
    private Button btnSubmitAuth;
    private Button btnQuickPatient, btnQuickDoctor, btnQuickStaff, btnQuickNurse, btnQuickAdmin, btnQuickOwner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        com.phongkham.app.network.TcpClient.initialize(this);
        setContentView(R.layout.activity_auth);

        sessionManager = new SessionManager(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        tvAuthTitle = findViewById(R.id.tvAuthTitle);
        tvAuthSubtitle = findViewById(R.id.tvAuthSubtitle);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvSwitchAuthMode = findViewById(R.id.tvSwitchAuthMode);
        layoutFullName = findViewById(R.id.layoutFullName);
        etFullName = findViewById(R.id.etFullName);
        etRegisterPhone = findViewById(R.id.etRegisterPhone);
        etAddress = findViewById(R.id.etAddress);
        etEmergencyContact = findViewById(R.id.etEmergencyContact);
        etAccount = findViewById(R.id.etAccount);
        etPassword = findViewById(R.id.etPassword);
        btnSubmitAuth = findViewById(R.id.btnSubmitAuth);

        btnQuickPatient = findViewById(R.id.btnQuickPatient);
        btnQuickDoctor = findViewById(R.id.btnQuickDoctor);
        btnQuickStaff = findViewById(R.id.btnQuickStaff);
        btnQuickNurse = findViewById(R.id.btnQuickNurse);
        btnQuickAdmin = findViewById(R.id.btnQuickAdmin);
        btnQuickOwner = findViewById(R.id.btnQuickOwner);
    }

    private void setupListeners() {
        btnQuickPatient.setOnClickListener(v -> fillDemoAccount("benhnhan@gmail.com", "123456"));
        btnQuickDoctor.setOnClickListener(v -> fillDemoAccount("bacsi@gmail.com", "123456"));
        btnQuickStaff.setOnClickListener(v -> fillDemoAccount("letan@gmail.com", "123456"));
        if (btnQuickNurse != null) {
            btnQuickNurse.setOnClickListener(v -> fillDemoAccount("dieuduong@phongkham.test", "123456"));
        }
        btnQuickAdmin.setOnClickListener(v -> fillDemoAccount("admin@gmail.com", "123456"));
        if (btnQuickOwner != null) {
            btnQuickOwner.setOnClickListener(v -> fillDemoAccount("chuphongkham@gmail.com", "123456"));
        }

        tvSwitchAuthMode.setOnClickListener(v -> toggleAuthMode());
        btnSubmitAuth.setOnClickListener(v -> handleAuthSubmit());
        tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());
    }

    private void fillDemoAccount(String account, String pass) {
        if (!isLoginMode) toggleAuthMode();
        etAccount.setText(account);
        etPassword.setText(pass);
    }

    private void toggleAuthMode() {
        isLoginMode = !isLoginMode;
        if (isLoginMode) {
            tvAuthTitle.setText("Phòng Khám Lê Lợi");
            tvAuthSubtitle.setText("Chuyên Khoa Cơ Xương Khớp & Cột Sống");
            layoutFullName.setVisibility(View.GONE);
            tvForgotPassword.setVisibility(View.VISIBLE);
            btnSubmitAuth.setText("ĐĂNG NHẬP");
            tvSwitchAuthMode.setText("Chưa có tài khoản? Đăng ký ngay");
        } else {
            tvAuthTitle.setText("Đăng Ký Khám Bệnh");
            tvAuthSubtitle.setText("Tạo hồ sơ bệnh nhân cơ xương khớp để đặt lịch");
            layoutFullName.setVisibility(View.VISIBLE);
            tvForgotPassword.setVisibility(View.GONE);
            btnSubmitAuth.setText("ĐĂNG KÝ");
            tvSwitchAuthMode.setText("Đã có tài khoản? Đăng nhập ngay");
        }
    }

    private void handleAuthSubmit() {
        String account = etAccount.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (account.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin tài khoản và mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isLoginMode) {
            JSONObject loginData = new JSONObject();
            try {
                loginData.put("account", account);
                loginData.put("password", password);
            } catch (Exception ignored) {}

            btnSubmitAuth.setEnabled(false);
            TcpClient.sendRequest("AUTH_LOGIN", loginData, new TcpClient.ResponseCallback() {
                @Override
                public void onSuccess(JSONObject response) {
                    btnSubmitAuth.setEnabled(true);
                    JSONObject userObj = response.optJSONObject("user");
                    if (userObj != null) {
                        User user = new User();
                        user.setId(userObj.optInt("id"));
                        user.setFullName(userObj.optString("fullName"));
                        user.setEmail(userObj.optString("email"));
                        user.setPhone(userObj.optString("phone"));
                        user.setRole(userObj.optString("role"));
                        user.setLocked(userObj.optBoolean("isLocked", false));

                        TcpClient.setSessionToken(response.optString("token"));
                        sessionManager.createLoginSession(user);
                        Toast.makeText(AuthActivity.this, "Đăng nhập thành công! Xin chào " + user.getFullName(), Toast.LENGTH_SHORT).show();
                        if (userObj.optBoolean("mustChangePassword")) {
                            startActivity(new Intent(AuthActivity.this, ChangePasswordActivity.class));
                            finish();
                        } else navigateToRoleHome(user.getRole());
                        return;
                    }
                    showAuthError("Không thể xác thực tài khoản trên máy chủ.");
                }

                @Override
                public void onError(String errorMessage) {
                    btnSubmitAuth.setEnabled(true);
                    showAuthError(errorMessage);
                }
            });
        } else {
            String fullName = etFullName.getText().toString().trim();
            String phone = etRegisterPhone != null ? etRegisterPhone.getText().toString().trim() : "";
            String address = etAddress != null ? etAddress.getText().toString().trim() : "";
            String emergencyContact = etEmergencyContact != null ? etEmergencyContact.getText().toString().trim() : "";

            if (fullName.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập họ và tên của bạn!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (phone.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập số điện thoại của bạn!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!phone.matches("^(0|\\+84)[35789][0-9]{8}$")) {
                Toast.makeText(this, "Số điện thoại không hợp lệ! Vui lòng nhập đúng 10 số (bắt đầu bằng 03, 05, 07, 08, 09)", Toast.LENGTH_LONG).show();
                return;
            }

            if (address.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập địa chỉ nơi ở của bạn!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (emergencyContact.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập thông tin người thân liên hệ khi khẩn cấp!", Toast.LENGTH_SHORT).show();
                return;
            }

            registerWithOtp(fullName, phone, address, emergencyContact, account, password);
        }
    }

    private void showAuthError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void registerWithOtp(String fullName, String phone, String address, String emergencyContact,
                                 String account, String password) {
        JSONObject data = new JSONObject();
        try {
            data.put("fullName", fullName);
            data.put("phone", phone);
            data.put("email", account.contains("@") ? account : "");
            data.put("address", address);
            data.put("emergencyContactPhone", emergencyContact);
            data.put("password", password);
        } catch (org.json.JSONException e) {
            showAuthError("Không thể gửi thông tin đăng ký.");
            return;
        }
        requestOtp("AUTH_REGISTER_REQUEST", "AUTH_REGISTER", data, "phone", () -> {
            if (!isLoginMode) toggleAuthMode();
            etPassword.setText("");
            showAuthError("Đã xác minh và tạo tài khoản. Vui lòng đăng nhập.");
        });
    }

    private void showForgotPasswordDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_forgot_password, null);
        EditText account = view.findViewById(R.id.etResetAccount);
        EditText password = view.findViewById(R.id.etNewPass);
        new AlertDialog.Builder(this)
                .setTitle("Đặt lại mật khẩu")
                .setView(view)
                .setPositiveButton("Yêu cầu OTP", (dialog, which) -> {
                    JSONObject data = new JSONObject();
                    try {
                        data.put("account", account.getText().toString().trim());
                        data.put("password", password.getText().toString());
                    } catch (org.json.JSONException e) {
                        showAuthError("Không thể gửi thông tin đặt lại mật khẩu.");
                        return;
                    }
                    requestOtp("AUTH_RESET_REQUEST", "AUTH_RESET_PASSWORD", data, "account", () ->
                            showAuthError("Đã đặt lại mật khẩu. Vui lòng đăng nhập."));
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void requestOtp(String requestAction, String verifyAction, JSONObject data, String targetField,
                            Runnable onVerified) {
        String target = data.optString(targetField);
        String password = data.optString("password");
        if (target.isEmpty() || password.length() < 8 || password.length() > 128) {
            showAuthError("Nhập tài khoản và mật khẩu từ 8 đến 128 ký tự.");
            return;
        }
        JSONObject request = new JSONObject();
        try {
            request.put(targetField, target);
        } catch (org.json.JSONException e) {
            showAuthError("Không thể gửi yêu cầu OTP.");
            return;
        }
        btnSubmitAuth.setEnabled(false);
        TcpClient.sendRequest(requestAction, request, new TcpClient.ResponseCallback() {
            @Override
            public void onSuccess(JSONObject response) {
                btnSubmitAuth.setEnabled(true);
                JSONObject payload = response.optJSONObject("data");
                if (payload == null) {
                    showAuthError("Máy chủ chưa cấp mã xác minh.");
                    return;
                }
                showOtpDialog(verifyAction, data, payload.optString("challengeId"), onVerified);
            }

            @Override
            public void onError(String message) {
                btnSubmitAuth.setEnabled(true);
                showAuthError(message);
            }
        });
    }

    private void showOtpDialog(String verifyAction, JSONObject data, String challengeId, Runnable onVerified) {
        EditText otp = new EditText(this);
        otp.setHint("Mã OTP gồm 6 chữ số");
        otp.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        otp.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(6)});
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Xác minh OTP")
                .setMessage("Mã xác minh kiểm thử: " + challengeId)
                .setView(otp)
                .setPositiveButton("Xác minh", null)
                .setNegativeButton("Hủy", null)
                .create();
        dialog.setOnShowListener(ignored -> {
            Button verify = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            verify.setOnClickListener(button -> {
                String candidate = otp.getText().toString();
                if (!candidate.matches("[0-9]{6}")) {
                    otp.setError("Nhập đủ 6 chữ số.");
                    return;
                }
                try {
                    data.put("challengeId", challengeId);
                    data.put("otp", candidate);
                } catch (org.json.JSONException e) {
                    showAuthError("Không thể gửi mã xác minh.");
                    return;
                }
                verify.setEnabled(false);
                TcpClient.sendRequest(verifyAction, data, new TcpClient.ResponseCallback() {
                    @Override
                    public void onSuccess(JSONObject response) {
                        dialog.dismiss();
                        onVerified.run();
                    }

                    @Override
                    public void onError(String message) {
                        verify.setEnabled(true);
                        otp.setError(message);
                    }
                });
            });
        });
        dialog.show();
    }

    private void navigateToRoleHome(String role) {
        Intent intent;
        switch (role) {
            case User.ROLE_DOCTOR:
                intent = new Intent(this, DoctorMainActivity.class);
                break;
            case User.ROLE_STAFF:
                intent = new Intent(this, StaffMainActivity.class);
                break;
            case User.ROLE_NURSE:
                intent = new Intent(this, com.phongkham.app.activities.staff.NurseMainActivity.class);
                break;
            case User.ROLE_ADMIN:
                intent = new Intent(this, AdminMainActivity.class);
                break;
            case "HR_MANAGER":
            case "OPS_MANAGER":
            case "FACILITY":
                intent = new Intent(this, ClinicOperationsActivity.class);
                break;
            case User.ROLE_ACCOUNTANT:
                intent = new Intent(this, com.phongkham.app.activities.staff.StaffAppointmentsActivity.class);
                break;
            case User.ROLE_OWNER:
                intent = new Intent(this, com.phongkham.app.activities.owner.OwnerMainActivity.class);
                break;
            default:
                intent = new Intent(this, PatientMainActivity.class);
                break;
        }
        startActivity(intent);
        finish();
    }
}
