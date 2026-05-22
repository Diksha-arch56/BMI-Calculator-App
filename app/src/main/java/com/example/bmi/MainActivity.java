package com.example.bmi;

import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class MainActivity extends AppCompatActivity {

    EditText editAge, editHeight, editWeight;
    RadioButton radioMale, radioFemale;
    Button btnCalculate, btnReset;
    TextView resultValue, resultCategory, resultTip;
    TextView tabUs, tabMetric, tabOther;
    CardView resultCard;

    // Current unit system
    private String currentUnit = "US";

    private static final int COLOR_UNDERWEIGHT = 0xFF4A90E2;
    private static final int COLOR_NORMAL      = 0xFF4CAF50;
    private static final int COLOR_OVERWEIGHT  = 0xFFFF9800;
    private static final int COLOR_OBESE       = 0xFFF44336;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editAge        = findViewById(R.id.editText_age);
        editHeight     = findViewById(R.id.editText_cm);
        editWeight     = findViewById(R.id.editText_kg);
        radioMale      = findViewById(R.id.radio_male);
        radioFemale    = findViewById(R.id.radio_female);
        btnCalculate   = findViewById(R.id.button_calculate);
        btnReset       = findViewById(R.id.button_reset);
        resultValue    = findViewById(R.id.result_value);
        resultCategory = findViewById(R.id.result_category);
        resultTip      = findViewById(R.id.result_tip);
        resultCard     = findViewById(R.id.result_card);
        tabUs          = findViewById(R.id.tab_us);
        tabMetric      = findViewById(R.id.tab_metric);
        tabOther       = findViewById(R.id.tab_other);

        fixRadioButtonColors();

        // Unit tab listeners
        tabUs.setOnClickListener(v -> switchUnit("US"));
        tabMetric.setOnClickListener(v -> switchUnit("Metric"));
        tabOther.setOnClickListener(v -> switchUnit("Other"));

        btnCalculate.setOnClickListener(v -> onCalculate());
        btnReset.setOnClickListener(v -> onReset());

        updateHints();

        // Entrance fade
        View root = findViewById(android.R.id.content);
        root.setAlpha(0f);
        root.animate().alpha(1f).setDuration(500).start();
    }

    // ─────────────────────────────────────────
    //  Fix radio button — remove Android blue tint
    // ─────────────────────────────────────────
    private void fixRadioButtonColors() {
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{-android.R.attr.state_checked}
        };
        int[] colors = new int[]{
                Color.parseColor("#FFFFFF"),   // checked  → white
                Color.parseColor("#55FFFFFF")  // unchecked → dim white
        };
        ColorStateList radioColors = new ColorStateList(states, colors);
        radioMale.setButtonTintList(radioColors);
        radioFemale.setButtonTintList(radioColors);

        // Text color fix too
        radioMale.setTextColor(Color.parseColor("#CCFFFFFF"));
        radioFemale.setTextColor(Color.parseColor("#CCFFFFFF"));
    }

    // ─────────────────────────────────────────
    //  Unit switching
    // ─────────────────────────────────────────
    private void switchUnit(String unit) {
        currentUnit = unit;

        resetTab(tabUs);
        resetTab(tabMetric);
        resetTab(tabOther);

        switch (unit) {
            case "US":     selectTab(tabUs);     break;
            case "Metric": selectTab(tabMetric); break;
            case "Other":  selectTab(tabOther);  break;
        }

        editHeight.setText("");
        editWeight.setText("");
        updateHints();
    }

    private void selectTab(TextView tab) {
        tab.setBackgroundResource(R.drawable.tab_selected_bg);
        tab.setTextColor(Color.parseColor("#0F1117"));
    }

    private void resetTab(TextView tab) {
        tab.setBackground(null);
        tab.setTextColor(Color.parseColor("#66FFFFFF"));
    }

    private void updateHints() {
        switch (currentUnit) {
            case "US":
                editHeight.setHint("ft.in  (e.g. 5.10 = 5ft 10in)");
                editWeight.setHint("Weight (lbs)");
                break;
            case "Metric":
                editHeight.setHint("Height (cm)");
                editWeight.setHint("Weight (kg)");
                break;
            case "Other":
                editHeight.setHint("Height (inches)  e.g. 70");
                editWeight.setHint("Weight (lbs)");
                break;
        }
    }

    // ─────────────────────────────────────────
    //  Calculate BMI
    // ─────────────────────────────────────────
    private void onCalculate() {
        String ageStr    = editAge.getText().toString().trim();
        String heightStr = editHeight.getText().toString().trim();
        String weightStr = editWeight.getText().toString().trim();

        if (ageStr.isEmpty() || heightStr.isEmpty() || weightStr.isEmpty()) {
            shakeCard();
            resultCategory.setText("Fill all fields first");
            resultCategory.setTextColor(COLOR_OVERWEIGHT);
            resultValue.setText("!");
            resultTip.setText("Age, height, and weight are required.");
            return;
        }

        try {
            int   age      = Integer.parseInt(ageStr);
            float heightM  = convertHeightToMeters(heightStr);
            float weightKg = convertWeightToKg(weightStr);

            if (age <= 0 || heightM <= 0 || weightKg <= 0) {
                resultCategory.setText("Invalid values");
                resultCategory.setTextColor(COLOR_OBESE);
                resultValue.setText("?");
                return;
            }

            float  bmi = weightKg / (heightM * heightM);
            String category;
            int    color;
            String tip;

            if (bmi < 18.5f) {
                category = "Underweight";
                color    = COLOR_UNDERWEIGHT;
                tip      = "Consider a balanced, nutrient-rich diet.";
            } else if (bmi < 25f) {
                category = "Normal weight";
                color    = COLOR_NORMAL;
                tip      = "Great! Keep up your healthy lifestyle.";
            } else if (bmi < 30f) {
                category = "Overweight";
                color    = COLOR_OVERWEIGHT;
                tip      = "Light exercise and mindful eating can help.";
            } else {
                category = "Obese";
                color    = COLOR_OBESE;
                tip      = "Consult a doctor for a personalised plan.";
            }

            animateBmiCounter(bmi, color);
            resultCategory.setText(category);
            resultCategory.setTextColor(color);
            resultTip.setText(tip);
            bounceCard();

        } catch (NumberFormatException e) {
            resultCategory.setText("Check your numbers");
            resultCategory.setTextColor(COLOR_OBESE);
            resultValue.setText("Err");
        }
    }

    // ─────────────────────────────────────────
    //  Unit conversion helpers
    // ─────────────────────────────────────────
    private float convertHeightToMeters(String input) throws NumberFormatException {
        switch (currentUnit) {

            case "Metric":
                // cm → m
                return Float.parseFloat(input) / 100f;

            case "US":
                // Format: feet.inches — e.g. "5.10" = 5ft 10in, "5.9" = 5ft 9in
                if (input.contains(".")) {
                    String[] parts  = input.split("\\.");
                    float feet      = Float.parseFloat(parts[0]);
                    float inches    = Float.parseFloat(parts[1]);
                    // "5.1" → 1 inch, "5.10" → 10 inches (already correct as float parse)
                    float totalIn   = (feet * 12f) + inches;
                    return totalIn * 0.0254f;
                } else {
                    // Only feet given
                    float feet = Float.parseFloat(input);
                    return (feet * 12f) * 0.0254f;
                }

            case "Other":
                // inches → m
                return Float.parseFloat(input) * 0.0254f;

            default:
                return Float.parseFloat(input) / 100f;
        }
    }

    private float convertWeightToKg(String input) throws NumberFormatException {
        switch (currentUnit) {
            case "Metric":
                return Float.parseFloat(input);          // kg already
            case "US":
            case "Other":
                return Float.parseFloat(input) * 0.453592f; // lbs → kg
            default:
                return Float.parseFloat(input);
        }
    }

    // ─────────────────────────────────────────
    //  Animations
    // ─────────────────────────────────────────
    private void animateBmiCounter(float target, int color) {
        ValueAnimator anim = ValueAnimator.ofFloat(0f, target);
        anim.setDuration(1000);
        anim.setInterpolator(new DecelerateInterpolator(1.5f));
        anim.addUpdateListener(animation -> {
            float val = (float) animation.getAnimatedValue();
            resultValue.setText(String.format("%.1f", val));
            resultValue.setTextColor(color);
        });
        anim.start();
    }

    private void bounceCard() {
        resultCard.setScaleX(0.96f);
        resultCard.setScaleY(0.96f);
        resultCard.animate()
                .scaleX(1f).scaleY(1f)
                .setDuration(400)
                .setInterpolator(new OvershootInterpolator(2f))
                .start();
    }

    private void shakeCard() {
        resultCard.animate().translationX(-12f).setDuration(60).withEndAction(() ->
                resultCard.animate().translationX(12f).setDuration(60).withEndAction(() ->
                        resultCard.animate().translationX(-8f).setDuration(60).withEndAction(() ->
                                resultCard.animate().translationX(8f).setDuration(60).withEndAction(() ->
                                        resultCard.animate().translationX(0f).setDuration(60).start()
                                ).start()).start()).start()).start();
    }

    // ─────────────────────────────────────────
    //  Reset
    // ─────────────────────────────────────────
    private void onReset() {
        editAge.setText("");
        editHeight.setText("");
        editWeight.setText("");
        radioMale.setChecked(false);
        radioFemale.setChecked(false);

        resultValue.setText("—");
        resultValue.setTextColor(0xFFFFFFFF);
        resultCategory.setText("Enter details");
        resultCategory.setTextColor(0xFF4A90E2);
        resultTip.setText("Fill in your details below");
    }
}