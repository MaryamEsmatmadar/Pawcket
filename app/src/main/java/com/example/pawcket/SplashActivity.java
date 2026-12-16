package com.example.pawcket;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    // UI elements
    private ImageView imgSplashCat;
    private ImageView imgLoadingPaw;

    private TextView tvAppTitle;
    private TextView tvSubtitle;

    // Navigation handler
    private Handler handler = new Handler(Looper.getMainLooper());

    private Runnable navigationRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        initializeViews();

        startAnimations();

        navigateToSignUp();
    }


    // Connect Java variables to XML views
    private void initializeViews() {

        imgSplashCat = findViewById(R.id.imgSplashCat);
        imgLoadingPaw = findViewById(R.id.imgLoadingPaw);

        tvAppTitle = findViewById(R.id.tvAppTitle);
        tvSubtitle = findViewById(R.id.tvSubtitle);

    }


    // Start all splash screen animations
    private void startAnimations() {

        // Initially hide title and subtitle
        tvAppTitle.setAlpha(0f);
        tvSubtitle.setAlpha(0f);

        // -------------------------
        // 1. CAT FLOATING ANIMATION
        // -------------------------

        ObjectAnimator catFloat = ObjectAnimator.ofFloat(
                imgSplashCat,
                View.TRANSLATION_Y,
                0f,
                -14f
        );

        catFloat.setDuration(1400);
        catFloat.setRepeatCount(ValueAnimator.INFINITE);
        catFloat.setRepeatMode(ValueAnimator.REVERSE);
        catFloat.setInterpolator(
                new AccelerateDecelerateInterpolator()
        );

        catFloat.start();


        // -------------------------
        // 2. TITLE FADE IN
        // -------------------------

        ObjectAnimator titleFade = ObjectAnimator.ofFloat(
                tvAppTitle,
                View.ALPHA,
                0f,
                1f
        );

        titleFade.setDuration(900);
        titleFade.setStartDelay(400);

        titleFade.start();


        // -------------------------
        // 3. SUBTITLE FADE IN
        // -------------------------

        ObjectAnimator subtitleFade = ObjectAnimator.ofFloat(
                tvSubtitle,
                View.ALPHA,
                0f,
                1f
        );

        subtitleFade.setDuration(900);
        subtitleFade.setStartDelay(750);

        subtitleFade.start();


        // -------------------------
        // 4. PAW LOADING ANIMATION
        // -------------------------

        ObjectAnimator pawScaleX = ObjectAnimator.ofFloat(
                imgLoadingPaw,
                View.SCALE_X,
                0.85f,
                1.15f
        );

        ObjectAnimator pawScaleY = ObjectAnimator.ofFloat(
                imgLoadingPaw,
                View.SCALE_Y,
                0.85f,
                1.15f
        );

        ObjectAnimator pawAlpha = ObjectAnimator.ofFloat(
                imgLoadingPaw,
                View.ALPHA,
                0.55f,
                1f
        );

        AnimatorSet pawAnimation = new AnimatorSet();

        pawAnimation.playTogether(
                pawScaleX,
                pawScaleY,
                pawAlpha
        );

        pawAnimation.setDuration(750);
        pawAnimation.setStartDelay(300);
        pawAnimation.setInterpolator(
                new AccelerateDecelerateInterpolator()
        );

        pawScaleX.setRepeatCount(ValueAnimator.INFINITE);
        pawScaleY.setRepeatCount(ValueAnimator.INFINITE);
        pawAlpha.setRepeatCount(ValueAnimator.INFINITE);

        pawScaleX.setRepeatMode(ValueAnimator.REVERSE);
        pawScaleY.setRepeatMode(ValueAnimator.REVERSE);
        pawAlpha.setRepeatMode(ValueAnimator.REVERSE);

        pawAnimation.start();

    }


    // Navigate to Create Account screen
    private void navigateToSignUp() {

        navigationRunnable = () -> {

            if (isFinishing() || isDestroyed()) {
                return;
            }

            android.content.SharedPreferences prefs = getSharedPreferences("PawcketLoginPrefs", MODE_PRIVATE);
            boolean rememberedSession = prefs.getBoolean("remember_me", false)
                    && prefs.getBoolean("session_active", false);
            Intent intent = new Intent(
                    SplashActivity.this,
                    rememberedSession ? HomeActivity.class : LoginActivity.class
            );

            startActivity(intent);

            finish();

        };

        handler.postDelayed(navigationRunnable, 4000);

    }


    @Override
    protected void onDestroy() {

        if (navigationRunnable != null) {
            handler.removeCallbacks(navigationRunnable);
        }

        super.onDestroy();

    }

}
