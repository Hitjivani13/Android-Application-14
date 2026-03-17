package com.example.project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.animation.AlphaAnimation;
import android.view.animation.AnimationSet;
import android.view.animation.ScaleAnimation;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_ROLE = "user_role";
    private static final String KEY_LOGGED_IN = "logged_in";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        animateViews();

        new android.os.Handler().postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            boolean loggedIn = prefs.getBoolean(KEY_LOGGED_IN, false);
            String role = prefs.getString(KEY_ROLE, "");

            Intent intent;
            if (loggedIn && !role.isEmpty()) {
                // Already logged in, go to main
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                // Not logged in, go to login
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2200);
    }

    private void animateViews() {
        AnimationSet logoAnim = new AnimationSet(true);
        ScaleAnimation scale = new ScaleAnimation(0.5f, 1f, 0.5f, 1f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f);
        scale.setDuration(600);
        AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
        fadeIn.setDuration(600);
        logoAnim.addAnimation(scale);
        logoAnim.addAnimation(fadeIn);
        logoAnim.setFillAfter(true);

        AlphaAnimation textFade = new AlphaAnimation(0f, 1f);
        textFade.setStartOffset(400);
        textFade.setDuration(600);
        textFade.setFillAfter(true);

        AlphaAnimation progressFade = new AlphaAnimation(0f, 1f);
        progressFade.setStartOffset(800);
        progressFade.setDuration(500);
        progressFade.setFillAfter(true);

        findViewById(R.id.iv_logo).startAnimation(logoAnim);
        findViewById(R.id.tv_app_name).startAnimation(textFade);
        findViewById(R.id.tv_tagline).startAnimation(textFade);
        findViewById(R.id.progress).startAnimation(progressFade);
    }
}
