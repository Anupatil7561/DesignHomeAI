package com.designhome.ai;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class LayoutsActivity extends AppCompatActivity {

    private LinearLayout layoutsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(0xFF050505);
        getWindow().setNavigationBarColor(0xFF050505);

        createScreen();
    }

    private void createScreen() {

        LinearLayout root =
                new LinearLayout(this);

        root.setOrientation(
                LinearLayout.VERTICAL
        );

        root.setBackgroundColor(
                Color.rgb(5, 5, 5)
        );

        root.setPadding(
                dp(24),
                dp(28),
                dp(24),
                0
        );

        // -----------------------------------------
        // HEADER
        // -----------------------------------------

        LinearLayout header =
                new LinearLayout(this);

        header.setGravity(
                Gravity.CENTER_VERTICAL
        );

        TextView title =
                createText(
                        "Choose Your Layout",
                        34,
                        Color.WHITE
                );

        title.setTypeface(
                android.graphics.Typeface.DEFAULT_BOLD
        );

        header.addView(
                title,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        TextView step =
                createText(
                        "STEP 3 / 4",
                        11,
                        0xFF8E8E93
                );

        header.addView(step);

        root.addView(header);

        // -----------------------------------------
        // DESCRIPTION
        // -----------------------------------------

        TextView description =
                createText(
                        "5 AI-generated floor plans matched to your plot.",
                        15,
                        0xFF8E8E93
                );

        LinearLayout.LayoutParams descParams =
                new LinearLayout.LayoutParams(
                        -1,
                        -2
                );

        descParams.topMargin =
                dp(10);

        root.addView(
                description,
                descParams
        );

        // -----------------------------------------
        // SCROLL
        // -----------------------------------------

        ScrollView scroll =
                new ScrollView(this);

        scroll.setOverScrollMode(
                View.OVER_SCROLL_NEVER
        );

        layoutsContainer =
                new LinearLayout(this);

        layoutsContainer.setOrientation(
                LinearLayout.VERTICAL
        );

        LinearLayout.LayoutParams containerParams =
                new LinearLayout.LayoutParams(
                        -1,
                        -2
                );

        containerParams.topMargin =
                dp(26);

        scroll.addView(
                layoutsContainer,
                containerParams
        );

        root.addView(
                scroll,
                new LinearLayout.LayoutParams(
                        -1,
                        0,
                        1
                )
        );

        setContentView(root);

        loadLayouts();
    }

    private void loadLayouts() {

        double width =
                getIntent().getDoubleExtra(
                        "width",
                        40
                );

        double length =
                getIntent().getDoubleExtra(
                        "length",
                        60
                );

        int floors =
                getIntent().getIntExtra(
                        "floors",
                        2
                );

        int bedrooms =
                getIntent().getIntExtra(
                        "bedrooms",
                        3
                );

        int bathrooms =
                getIntent().getIntExtra(
                        "bathrooms",
                        2
                );

        try {
            List<LayoutModel> layouts =
                    LayoutGenerator.generate(
                            width,
                            length,
                            floors,
                            bedrooms,
                            bathrooms
                    );

            for (LayoutModel layout : layouts) {
                addLayoutCard(layout);
            }
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void addLayoutCard(
            LayoutModel layout
    ) {

        LinearLayout card =
                new LinearLayout(this);

        card.setOrientation(
                LinearLayout.VERTICAL
        );

        card.setPadding(
                dp(12),
                dp(12),
                dp(12),
                dp(16)
        );

        card.setBackgroundResource(
                R.drawable.layout_card_background
        );

        // -----------------------------------------
        // FLOOR PLAN
        // -----------------------------------------

        ArchitecturalFloorPlanView planView =
                new ArchitecturalFloorPlanView(this);

        planView.setLayout(layout);
        planView.setFloor(0);

        card.addView(
                planView,
                new LinearLayout.LayoutParams(
                        -1,
                        dp(360)
                )
        );

        // -----------------------------------------
        // STYLE
        // -----------------------------------------

        TextView style =
                createText(
                        layout.style,
                        10,
                        0xFFE2D5C4
                );

        style.setTypeface(
                android.graphics.Typeface.DEFAULT_BOLD
        );

        LinearLayout.LayoutParams styleParams =
                new LinearLayout.LayoutParams(
                        -2,
                        -2
                );

        styleParams.topMargin =
                dp(14);

        card.addView(
                style,
                styleParams
        );

        // -----------------------------------------
        // NAME
        // -----------------------------------------

        TextView name =
                createText(
                        layout.bedrooms + "BHK " + layout.name,
                        22,
                        Color.WHITE
                );

        name.setTypeface(
                android.graphics.Typeface.DEFAULT_BOLD
        );

        LinearLayout.LayoutParams nameParams =
                new LinearLayout.LayoutParams(
                        -1,
                        -2
                );

        nameParams.topMargin =
                dp(5);

        card.addView(
                name,
                nameParams
        );

        // -----------------------------------------
        // DESCRIPTION
        // -----------------------------------------

        TextView description =
                createText(
                        layout.description,
                        13,
                        0xFF8E8E93
                );

        description.setLineSpacing(
                dp(2),
                1
        );

        LinearLayout.LayoutParams descParams =
                new LinearLayout.LayoutParams(
                        -1,
                        -2
                );

        descParams.topMargin =
                dp(7);

        card.addView(
                description,
                descParams
        );

        // -----------------------------------------
        // SPECS
        // -----------------------------------------

        NumberFormat formatter =
                NumberFormat.getNumberInstance(
                        Locale.US
                );

        formatter.setMaximumFractionDigits(0);

        String specs =
                formatter.format(layout.getTotalArea())
                        + " SQFT   •   "
                        + layout.floors
                        + " FLOORS   •   "
                        + layout.bedrooms
                        + " BEDS   •   "
                        + layout.bathrooms
                        + " BATHS";

        TextView specsView =
                createText(
                        specs,
                        10,
                        0xFF66666A
                );

        LinearLayout.LayoutParams specsParams =
                new LinearLayout.LayoutParams(
                        -1,
                        -2
                );

        specsParams.topMargin =
                dp(10);

        card.addView(
                specsView,
                specsParams
        );

        // -----------------------------------------
        // VIEW FULL PLAN
        // -----------------------------------------

        TextView viewButton =
                createButton(
                        "View Full Plan",
                        false
                );

        LinearLayout.LayoutParams viewParams =
                new LinearLayout.LayoutParams(
                        -1,
                        dp(48)
                );

        viewParams.topMargin =
                dp(15);

        card.addView(
                viewButton,
                viewParams
        );

        viewButton.setOnClickListener(v -> {

            android.content.Intent intent =
                    new android.content.Intent(
                            this,
                            FullPlanActivity.class
                    );

            intent.putExtra(
                    "layout",
                    layout
            );

            startActivity(intent);
        });

        // -----------------------------------------
        // SELECT
        // -----------------------------------------

        TextView selectButton =
                createButton(
                        "Select",
                        true
                );

        LinearLayout.LayoutParams selectParams =
                new LinearLayout.LayoutParams(
                        -1,
                        dp(52)
                );

        selectParams.topMargin =
                dp(8);

        card.addView(
                selectButton,
                selectParams
        );

        selectButton.setOnClickListener(v -> {

            Toast.makeText(
                    this,
                    layout.name + " selected",
                    Toast.LENGTH_SHORT
            ).show();

        });

        // -----------------------------------------
        // ADD CARD
        // -----------------------------------------

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        -1,
                        -2
                );

        cardParams.bottomMargin =
                dp(22);

        layoutsContainer.addView(
                card,
                cardParams
        );
    }

    private TextView createText(
            String text,
            float size,
            int color
    ) {

        TextView view =
                new TextView(this);

        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);

        return view;
    }

    private TextView createButton(
            String text,
            boolean primary
    ) {

        TextView button =
                createText(
                        text,
                        14,
                        primary
                                ? 0xFF050505
                                : Color.WHITE
                );

        button.setGravity(
                Gravity.CENTER
        );

        button.setTypeface(
                android.graphics.Typeface.DEFAULT_BOLD
        );

        button.setBackgroundResource(
                primary
                        ? R.drawable.primary_button
                        : R.drawable.secondary_button
        );

        return button;
    }

    private int dp(int value) {

        return (int) (
                value *
                        getResources()
                                .getDisplayMetrics()
                                .density
        );
    }
}