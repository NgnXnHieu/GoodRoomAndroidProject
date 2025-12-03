package com.example.login_logout.newui.old_activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.login_logout.R;
import com.example.login_logout.data.Service.ApiServices;
import com.example.login_logout.data.api2.UserApi;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText edtCode, edtPassword, edtConfirmPassword;
    private Button btnResetPassword;
    private UserApi userApi;
    private String email; // nhận từ Intent

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        edtCode = findViewById(R.id.edtCode);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnResetPassword = findViewById(R.id.btnResetPassword);

        userApi = ApiServices.getInstance().getUserApi();
        email = getIntent().getStringExtra("email");

        // ✅ LOGIC MỚI: Tự động gửi mã ngay khi mở màn hình
        if (email != null && !email.isEmpty()) {
            sendResetCode(email);
        } else {
            Toast.makeText(this, "Lỗi: Không tìm thấy email!", Toast.LENGTH_SHORT).show();
        }
        btnResetPassword.setOnClickListener(v -> {
            String code = edtCode.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();
            String confirmPassword = edtConfirmPassword.getText().toString().trim();

            if (TextUtils.isEmpty(code) || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmPassword)) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show();
                return;
            }

            userApi.resetPassword(email, code, password)
                    .enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(ResetPasswordActivity.this, "Đặt lại mật khẩu thành công!", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                try {
                                    String errorBody = response.errorBody().string();
                                    Toast.makeText(ResetPasswordActivity.this, "Thất bại: " + errorBody, Toast.LENGTH_LONG).show();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(ResetPasswordActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });

        });
    }

    private void sendResetCode(String email) {
        Toast.makeText(this, "Đang gửi mã xác nhận...", Toast.LENGTH_SHORT).show();
        Log.d("ResetActivity", "Bắt đầu gửi mã cho: " + email);

        Map<String, String> data = new HashMap<>();
        data.put("email", email);

        userApi.forgotPassword(data).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ResetPasswordActivity.this, "Mã đã được gửi vào email!", Toast.LENGTH_LONG).show();
                    Log.d("ResetActivity", "Gửi mã thành công");
                } else {
                    Toast.makeText(ResetPasswordActivity.this, "Lỗi gửi mã: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e("ResetActivity", "Lỗi kết nối gửi mã: " + t.getMessage());
                Toast.makeText(ResetPasswordActivity.this, "Lỗi kết nối khi gửi mã!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}