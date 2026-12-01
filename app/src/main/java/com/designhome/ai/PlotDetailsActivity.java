package com.designhome.ai;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.Locale;

public class PlotDetailsActivity extends AppCompatActivity {

    private EditText widthInput;
    private EditText lengthInput;
    private EditText floorsInput;
    private EditText bedroomsInput;
    private EditText bathroomsInput;
    private EditText budgetInput;

    private TextView totalAreaText;
    private TextView areaFormulaText;
    private TextView generateButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(0xFF050505);
        getWindow().setNavigationBarColor(0xFF050505);

        setContentView(R.layout.activity_plot_details);

        widthInput = findViewById(R.id.widthInput);
        lengthInput = findViewById(R.id.lengthInput);
        floorsInput = findViewById(R.id.floorsInput);
        bedroomsInput = findViewById(R.id.bedroomsInput);
        bathroomsInput = findViewById(R.id.bathroomsInput);
        budgetInput = findViewById(R.id.budgetInput);

        totalAreaText = findViewById(R.id.totalAreaText);
        areaFormulaText = findViewById(R.id.areaFormulaText);
        generateButton = findViewById(R.id.generateButton);

        TextWatcher areaWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {
                updateArea();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };

        widthInput.addTextChangedListener(areaWatcher);
        lengthInput.addTextChangedListener(areaWatcher);
        floorsInput.addTextChangedListener(areaWatcher);

        updateArea();

        generateButton.setOnClickListener(v -> validateAndGenerate());
    }

    private void updateArea() {

        double width = getDouble(widthInput);
        double length = getDouble(lengthInput);
        int floors = getInt(floorsInput);

        double area = width * length * floors;

        NumberFormat formatter =
                NumberFormat.getNumberInstance(Locale.US);

        formatter.setMaximumFractionDigits(0);

        totalAreaText.setText(formatter.format(area));

        String formula =
                formatDimension(width)
                        + " ft × "
                        + formatDimension(length)
                        + " ft × "
                        + floors
                        + (floors == 1 ? " floor" : " floors");

        areaFormulaText.setText(formula);
    }

    private void validateAndGenerate() {

        double width = getDouble(widthInput);
        double length = getDouble(lengthInput);

        int floors = getInt(floorsInput);
        int bedrooms = getInt(bedroomsInput);
        int bathrooms = getInt(bathroomsInput);

        if (width < 15) {
            widthInput.setError("Width must be at least 15 ft");
            widthInput.requestFocus();
            return;
        }

        if (length < 15) {
            lengthInput.setError("Length must be at least 15 ft");
            lengthInput.requestFocus();
            return;
        }

        if (floors < 1) {
            floorsInput.setError("Enter at least 1 floor");
            floorsInput.requestFocus();
            return;
        }

        if (bedrooms < 1) {
            bedroomsInput.setError("Enter at least 1 bedroom");
            bedroomsInput.requestFocus();
            return;
        }

        if (bathrooms < 1) {
            bathroomsInput.setError("Enter at least 1 bathroom");
            bathroomsInput.requestFocus();
            return;
        }

        android.content.Intent intent =
                new android.content.Intent(
                        PlotDetailsActivity.this,
                        LayoutsActivity.class
                );

        intent.putExtra("width", width);
        intent.putExtra("length", length);
        intent.putExtra("floors", floors);
        intent.putExtra("bedrooms", bedrooms);
        intent.putExtra("bathrooms", bathrooms);

        startActivity(intent);
    }

    private double getDouble(EditText editText) {

        try {
            String value = editText.getText().toString().trim();

            if (value.isEmpty()) {
                return 0;
            }

            return Double.parseDouble(value);

        } catch (Exception e) {
            return 0;
        }
    }

    private int getInt(EditText editText) {

        try {
            String value = editText.getText().toString().trim();

            if (value.isEmpty()) {
                return 0;
            }

            return Integer.parseInt(value);

        } catch (Exception e) {
            return 0;
        }
    }

    private String formatDimension(double value) {

        if (value == Math.floor(value)) {
            return String.valueOf((int) value);
        }

        return String.valueOf(value);
    }
}