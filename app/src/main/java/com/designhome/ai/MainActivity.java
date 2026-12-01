package com.designhome.ai;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private LinearLayout brandingContainer;
    private TextView logoD;
    private TextView designHomeText;
    private TextView withAiText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Dark status/navigation bars
        Window window = getWindow();
        window.setStatusBarColor(0xFF050505);
        window.setNavigationBarColor(0xFF050505);

        setContentView(R.layout.activity_main);

        brandingContainer = findViewById(R.id.brandingContainer);
        logoD = findViewById(R.id.logoD);
        designHomeText = findViewById(R.id.designHomeText);
        withAiText = findViewById(R.id.withAiText);

        startSplashAnimation();
    }

    private void startSplashAnimation() {

        // Initial state
        brandingContainer.setAlpha(0f);
        brandingContainer.setScaleX(0.92f);
        brandingContainer.setScaleY(0.92f);

        logoD.setAlpha(0f);
        designHomeText.setAlpha(0f);
        withAiText.setAlpha(0f);

        // Main logo/branding animation
        brandingContainer.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(900)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();

        // D appears slightly earlier
        logoD.animate()
                .alpha(1f)
                .setDuration(600)
                .setStartDelay(150)
                .start();

        // Design Home
        designHomeText.animate()
                .alpha(1f)
                .setDuration(650)
                .setStartDelay(350)
                .start();

        // WITH AI
        withAiText.animate()
                .alpha(1f)
                .setDuration(650)
                .setStartDelay(550)
                .start();

        new android.os.Handler().postDelayed(() -> {

            Intent intent = new Intent(MainActivity.this, HomeActivity.class);
            startActivity(intent);

            overridePendingTransition(
                    android.R.anim.fade_in,
                    android.R.anim.fade_out
            );

            finish();

        }, 2400);

        /*
         * The original app automatically moves to Home
         * after roughly 2–2.4 seconds.
         *
         * We'll connect this to HomeActivity after
         * creating the Home screen.
         */
    }
}