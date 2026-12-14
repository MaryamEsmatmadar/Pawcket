package com.example.pawcket;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.CheckBox;
import android.content.Intent;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // Input fields
    private EditText etUsername;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etConfirmPassword;

    // Password visibility icons
    private ImageView ivPasswordToggle;
    private ImageView ivConfirmToggle;

    // Other views
    private CheckBox cbTerms;
    private TextView btnSignUp;
    private TextView tvLogin;
    private ImageView btnBack;

    // Password visibility states
    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        initializeViews();

        // Set click listeners
        setupPasswordVisibility();
        setupButtons();
    }


    // Connect Java variables to XML views
    private void initializeViews() {

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        ivPasswordToggle = findViewById(R.id.ivPasswordToggle);
        ivConfirmToggle = findViewById(R.id.ivConfirmToggle);

        cbTerms = findViewById(R.id.cbTerms);

        btnSignUp = findViewById(R.id.btnSignUp);
        tvLogin = findViewById(R.id.tvLogin);
        btnBack = findViewById(R.id.btnBack);
    }


    // Show and hide passwords
    private void setupPasswordVisibility() {

        ivPasswordToggle.setOnClickListener(v -> {

            isPasswordVisible = !isPasswordVisible;

            if (isPasswordVisible) {

                etPassword.setTransformationMethod(
                        android.text.method.HideReturnsTransformationMethod
                                .getInstance()
                );

                ivPasswordToggle.setImageResource(
                        R.drawable.ic_visibility
                );

            } else {

                etPassword.setTransformationMethod(
                        android.text.method.PasswordTransformationMethod
                                .getInstance()
                );

                ivPasswordToggle.setImageResource(
                        R.drawable.ic_visibility_off
                );
            }

            etPassword.setSelection(etPassword.length());
        });


        ivConfirmToggle.setOnClickListener(v -> {

            isConfirmPasswordVisible = !isConfirmPasswordVisible;

            if (isConfirmPasswordVisible) {

                etConfirmPassword.setTransformationMethod(
                        android.text.method.HideReturnsTransformationMethod
                                .getInstance()
                );

                ivConfirmToggle.setImageResource(
                        R.drawable.ic_visibility
                );

            } else {

                etConfirmPassword.setTransformationMethod(
                        android.text.method.PasswordTransformationMethod
                                .getInstance()
                );

                ivConfirmToggle.setImageResource(
                        R.drawable.ic_visibility_off
                );
            }

            etConfirmPassword.setSelection(
                    etConfirmPassword.length()
            );
        });
    }


    // Set up button click events
    private void setupButtons() {

        btnSignUp.setOnClickListener(v -> registerUser());

        tvLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    LoginActivity.class
            );
            startActivity(intent);
        });
        btnBack.setOnClickListener(v -> finish());
    }


    // Validate registration information
    private void registerUser() {

        String username = etUsername.getText().toString().trim();

        String email = etEmail.getText().toString().trim();

        String password = etPassword.getText().toString();

        String confirmPassword =
                etConfirmPassword.getText().toString();


        // Check username
        if (TextUtils.isEmpty(username)) {

            etUsername.setError("Please enter your username");
            etUsername.requestFocus();
            return;
        }


        // Check email
        if (TextUtils.isEmpty(email)) {

            etEmail.setError("Please enter your email address");
            etEmail.requestFocus();
            return;
        }


        // Validate email format
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return;
        }


        // Check password
        if (TextUtils.isEmpty(password)) {

            etPassword.setError("Please enter a password");
            etPassword.requestFocus();
            return;
        }


        // Check password length
        if (password.length() < 8) {

            etPassword.setError(
                    "Password must be at least 8 characters"
            );

            etPassword.requestFocus();
            return;
        }


        // Check confirm password
        if (TextUtils.isEmpty(confirmPassword)) {

            etConfirmPassword.setError(
                    "Please confirm your password"
            );

            etConfirmPassword.requestFocus();
            return;
        }


        // Compare passwords
        if (!password.equals(confirmPassword)) {

            etConfirmPassword.setError(
                    "Passwords do not match"
            );

            etConfirmPassword.requestFocus();
            return;
        }


        // Check Terms and Conditions
        if (!cbTerms.isChecked()) {

            Toast.makeText(
                    MainActivity.this,
                    "Please accept the Terms & Conditions.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        // Hide keyboard
        View currentView = getCurrentFocus();

        if (currentView != null) {

            InputMethodManager imm =
                    (InputMethodManager) getSystemService(
                            Context.INPUT_METHOD_SERVICE
                    );

            if (imm != null) {
                imm.hideSoftInputFromWindow(
                        currentView.getWindowToken(), 0
                );
            }
        }


        // Registration validation successful
        Toast.makeText(
                MainActivity.this,
                "Account information is valid! Welcome!",
                Toast.LENGTH_LONG
        ).show();
    }
}
