package com.example.pawcket;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etLoginIdentifier;
    private EditText etLoginPassword;
    private ImageView ivPasswordToggle;
    private CheckBox cbRememberMe;
    private TextView btnLogin;
    private TextView tvForgotPassword;
    private TextView btnGoogle;
    private TextView tvSignUp;

    private boolean isPasswordVisible = false;

    private static final String PREFS_NAME = "PawcketLoginPrefs";
    private static final String KEY_REMEMBER = "remember_me";
    private static final String KEY_IDENTIFIER = "login_identifier";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initializeViews();
        loadRememberedIdentifier();
        setupPasswordVisibility();
        setupClickListeners();
    }

    private void initializeViews() {
        etLoginIdentifier = findViewById(R.id.etLoginIdentifier);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        ivPasswordToggle = findViewById(R.id.ivLoginPasswordToggle);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        btnLogin = findViewById(R.id.btnLogin);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        btnGoogle = findViewById(R.id.btnGoogle);
        tvSignUp = findViewById(R.id.tvSignUp);
    }

    private void loadRememberedIdentifier() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean remember = prefs.getBoolean(KEY_REMEMBER, false);

        cbRememberMe.setChecked(remember);

        if (remember) {
            etLoginIdentifier.setText(prefs.getString(KEY_IDENTIFIER, ""));
        }
    }

    private void setupPasswordVisibility() {
        ivPasswordToggle.setOnClickListener(v -> {
            isPasswordVisible = !isPasswordVisible;

            if (isPasswordVisible) {
                etLoginPassword.setTransformationMethod(
                        HideReturnsTransformationMethod.getInstance());
                ivPasswordToggle.setImageResource(R.drawable.ic_visibility);
            } else {
                etLoginPassword.setTransformationMethod(
                        PasswordTransformationMethod.getInstance());
                ivPasswordToggle.setImageResource(R.drawable.ic_visibility_off);
            }

            etLoginPassword.setSelection(etLoginPassword.length());
        });
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> validateLoginForm());

        tvSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
        });

        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(this,
                        "Password recovery is not connected yet.",
                        Toast.LENGTH_SHORT).show());

        btnGoogle.setOnClickListener(v ->
                Toast.makeText(this,
                        "Google Sign-In is not configured yet.",
                        Toast.LENGTH_SHORT).show());
    }

    private void validateLoginForm() {
        String identifier = etLoginIdentifier.getText().toString().trim();
        String password = etLoginPassword.getText().toString();

        if (TextUtils.isEmpty(identifier)) {
            etLoginIdentifier.setError("Please enter your username or email");
            etLoginIdentifier.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etLoginPassword.setError("Please enter your password");
            etLoginPassword.requestFocus();
            return;
        }

        saveRememberedIdentifier(identifier);
        // Prototype session: the current Sign Up screen does not persist accounts,
        // so this only demonstrates navigation and Remember Me, not secure authentication.
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                .putBoolean("session_active", cbRememberMe.isChecked())
                .apply();

        View focusedView = getCurrentFocus();
        if (focusedView != null) {
            InputMethodManager imm =
                    (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(focusedView.getWindowToken(), 0);
            }
        }

        // UI validation is ready. Real authentication requires saved user data
        // or a backend/API; the current Sign Up code does not save accounts.
        Intent homeIntent = new Intent(LoginActivity.this, HomeActivity.class);
        homeIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(homeIntent);
    }

    private void saveRememberedIdentifier(String identifier) {
        SharedPreferences.Editor editor =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();

        if (cbRememberMe.isChecked()) {
            editor.putBoolean(KEY_REMEMBER, true);
            editor.putString(KEY_IDENTIFIER, identifier);
        } else {
            editor.putBoolean(KEY_REMEMBER, false);
            editor.remove(KEY_IDENTIFIER);
        }

        editor.apply();
    }
}
