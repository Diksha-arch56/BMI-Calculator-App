package com.example.bmi;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 3200;

    private TextView bmiNumber, appName, tagline;
    private ImageView bodyImg;
    private View glowCircle;
    private LinearLayout dotLoader;
    private View dot1, dot2, dot3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Full screen immersive
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        setContentView(R.layout.activity_splash);

        glowCircle = findViewById(R.id.glow_circle);
        bodyImg = findViewById(R.id.splash_body_img);
        appName = findViewById(R.id.splash_app_name);
        bmiNumber = findViewById(R.id.splash_bmi_number);
        tagline = findViewById(R.id.splash_tagline);
        dotLoader = findViewById(R.id.dot_loader);
        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);

        startSplashAnimation();
    }

    private void startSplashAnimation() {

        // Step 1: Glow circle fades in
        glowCircle.animate()
                .alpha(1f)
                .setDuration(600)
                .setStartDelay(100)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Step 2: Body image scales + fades in
        bodyImg.setScaleX(0.7f);
        bodyImg.setScaleY(0.7f);
        bodyImg.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(700)
                .setStartDelay(200)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .start();

        // Step 3: App name slides up
        appName.setTranslationY(20f);
        appName.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .setStartDelay(600)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Step 4: Animated BMI number counts up (0.0 → 22.5)
        new Handler().postDelayed(() -> {
            bmiNumber.setAlpha(1f);
            ValueAnimator bmiAnim = ValueAnimator.ofFloat(0f, 22.5f);
            bmiAnim.setDuration(1400);
            bmiAnim.setInterpolator(new DecelerateInterpolator(1.5f));
            bmiAnim.addUpdateListener(animation -> {
                float val = (float) animation.getAnimatedValue();
                bmiNumber.setText(String.format("BMI  %.1f", val));
            });
            bmiAnim.start();
        }, 850);

        // Step 5: Tagline
        tagline.animate()
                .alpha(1f)
                .setDuration(500)
                .setStartDelay(1100)
                .start();

        // Step 6: Dot loader appears and animates
        new Handler().postDelayed(() -> {
            dotLoader.animate().alpha(1f).setDuration(300).start();
            animateDots();
        }, 1400);

        // Step 7: Navigate to MainActivity
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, SPLASH_DURATION);
    }

    private void animateDots() {
        // Sequentially pulse each dot
        pulseDot(dot1, 0);
        pulseDot(dot2, 250);
        pulseDot(dot3, 500);

        // Repeat every 900ms
        new Handler().postDelayed(this::animateDots, 900);
    }

    private void pulseDot(View dot, long delay) {
        dot.animate()
                .scaleX(1.5f)
                .scaleY(1.5f)
                .alpha(1f)
                .setDuration(200)
                .setStartDelay(delay)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> dot.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .alpha(0.4f)
                        .setDuration(200)
                        .start())
                .start();
    }
}