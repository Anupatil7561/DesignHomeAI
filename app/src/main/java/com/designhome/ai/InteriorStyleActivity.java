package com.designhome.ai;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

public class InteriorStyleActivity extends AppCompatActivity {

    private LayoutModel selectedLayout;
    private String selectedExterior;
    private String selectedInterior = "Luxury";

    private FrameLayout luxury;
    private FrameLayout minimal;
    private FrameLayout contemporary;
    private FrameLayout traditional;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        selectedLayout =
                (LayoutModel) getIntent()
                        .getSerializableExtra("layout");

        selectedExterior =
                getIntent()
                        .getStringExtra("exterior");

        if (selectedExterior == null) {
            selectedExterior = "Classic";
        }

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
                dp(20)
        );

        // =====================================================
        // HEADER
        // =====================================================

        LinearLayout header =
                new LinearLayout(this);

        header.setGravity(
                Gravity.CENTER_VERTICAL
        );

        TextView brand =
                createText(
                        "DESIGN HOME · AI",
                        14,
                        Color.WHITE
                );

        brand.setTypeface(
                Typeface.DEFAULT_BOLD
        );

        header.addView(
                brand,
                new LinearLayout.LayoutParams(
                        0,
                        -2,
                        1
                )
        );

        TextView step =
                createText(
                        "STEP 4 / 4",
                        13,
                        0xFF8E8E93
                );

        header.addView(step);

        root.addView(header);

        // =====================================================
        // TITLE
        // =====================================================

        TextView title =
                createText(
                        "Interior Theme",
                        38,
                        Color.WHITE
                );

        title.setTypeface(
                Typeface.DEFAULT_BOLD
        );

        LinearLayout.LayoutParams titleParams =
                new LinearLayout.LayoutParams(
                        -1,
                        -2
                );

        titleParams.topMargin = dp(55);

        root.addView(
                title,
                titleParams
        );

        // =====================================================
        // DESCRIPTION
        // =====================================================

        TextView description =
                createText(
                        "Set the soul of every room inside.",
                        16,
                        0xFF8E8E93
                );

        LinearLayout.LayoutParams descParams =
                new LinearLayout.LayoutParams(
                        -1,
                        -2
                );

        descParams.topMargin = dp(10);

        root.addView(
                description,
                descParams
        );

        // =====================================================
        // FIRST ROW
        // =====================================================

        LinearLayout row1 =
                createRow();

        luxury =
                createStyleCard(
                        "Luxury",
                        R.drawable.interior_luxury
                );

        minimal =
                createStyleCard(
                        "Minimal",
                        R.drawable.interior_minimal
                );

        row1.addView(
                luxury,
                cardParams()
        );

        row1.addView(
                minimal,
                cardParams()
        );

        LinearLayout.LayoutParams row1Params =
                new LinearLayout.LayoutParams(
                        -1,
                        0,
                        1
                );

        row1Params.topMargin = dp(28);

        root.addView(
                row1,
                row1Params
        );

        // =====================================================
        // SECOND ROW
        // =====================================================

        LinearLayout row2 =
                createRow();

        contemporary =
                createStyleCard(
                        "Contemporary",
                        R.drawable.interior_contemporary
                );

        traditional =
                createStyleCard(
                        "Traditional",
                        R.drawable.interior_traditional
                );

        row2.addView(
                contemporary,
                cardParams()
        );

        row2.addView(
                traditional,
                cardParams()
        );

        LinearLayout.LayoutParams row2Params =
                new LinearLayout.LayoutParams(
                        -1,
                        0,
                        1
                );

        row2Params.topMargin = dp(12);

        root.addView(
                row2,
                row2Params
        );

        // =====================================================
        // DEFAULT SELECTION
        // =====================================================

        updateSelection();

        // =====================================================
        // WALK THROUGH BUTTON
        // =====================================================

        TextView walkButton =
                createText(
                        "Walk Through in 3D",
                        16,
                        0xFF050505
                );

        walkButton.setGravity(
                Gravity.CENTER
        );

        walkButton.setTypeface(
                Typeface.DEFAULT_BOLD
        );

        walkButton.setBackground(
                rounded(
                        0xFFE2D5C4,
                        8
                )
        );

        walkButton.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            this,
                            WalkthroughActivity.class
                    );

            intent.putExtra(
                    "layout",
                    selectedLayout
            );

            intent.putExtra(
                    "exterior",
                    selectedExterior
            );

            intent.putExtra(
                    "interior",
                    selectedInterior
            );

            startActivity(intent);
        });

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        -1,
                        dp(58)
                );

        buttonParams.topMargin = dp(18);

        root.addView(
                walkButton,
                buttonParams
        );

        setContentView(root);
    }

    // =========================================================
    // IMAGE STYLE CARD
    // =========================================================

    private FrameLayout createStyleCard(
            String name,
            int imageRes
    ) {

        FrameLayout card =
                new FrameLayout(this);

        card.setClipToOutline(true);

        card.setBackground(
                rounded(
                        0xFF121212,
                        16
                )
        );

        // -----------------------------------------------------
        // IMAGE
        // -----------------------------------------------------

        ImageView image =
                new ImageView(this);

        image.setScaleType(
                ImageView.ScaleType.CENTER_CROP
        );

        Glide.with(this)
                .load(imageRes)
                .centerCrop()
                .into(image);

        card.addView(
                image,
                new FrameLayout.LayoutParams(
                        -1,
                        -1
                )
        );

        // -----------------------------------------------------
        // GRADIENT
        // -----------------------------------------------------

        View gradient =
                new View(this);

        GradientDrawable gradientDrawable =
                new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{
                                0x00000000,
                                0x00000000,
                                0xD9000000
                        }
                );

        gradient.setBackground(
                gradientDrawable
        );

        card.addView(
                gradient,
                new FrameLayout.LayoutParams(
                        -1,
                        -1
                )
        );

        // -----------------------------------------------------
        // LABEL
        // -----------------------------------------------------

        TextView label =
                createText(
                        name.toUpperCase(),
                        15,
                        Color.WHITE
                );

        label.setGravity(
                Gravity.CENTER
        );

        label.setTypeface(
                Typeface.DEFAULT_BOLD
        );

        FrameLayout.LayoutParams labelParams =
                new FrameLayout.LayoutParams(
                        -1,
                        dp(55),
                        Gravity.BOTTOM
                );

        labelParams.leftMargin = dp(8);
        labelParams.rightMargin = dp(8);
        labelParams.bottomMargin = dp(2);

        card.addView(
                label,
                labelParams
        );

        // -----------------------------------------------------
        // CLICK
        // -----------------------------------------------------

        card.setOnClickListener(v -> {

            selectedInterior = name;

            updateSelection();
        });

        return card;
    }

    // =========================================================
    // SELECTION
    // =========================================================

    private void updateSelection() {

        setCardState(
                luxury,
                selectedInterior.equals("Luxury")
        );

        setCardState(
                minimal,
                selectedInterior.equals("Minimal")
        );

        setCardState(
                contemporary,
                selectedInterior.equals("Contemporary")
        );

        setCardState(
                traditional,
                selectedInterior.equals("Traditional")
        );
    }

    private void setCardState(
            FrameLayout view,
            boolean selected
    ) {

        GradientDrawable borderDrawable =
                new GradientDrawable();

        borderDrawable.setColor(Color.TRANSPARENT);
        borderDrawable.setCornerRadius(dp(16));

        if (selected) {

            borderDrawable.setStroke(
                    dp(3),
                    0xFFE2D5C4
            );

        } else {

            borderDrawable.setStroke(
                    dp(1),
                    0xFF2C2C2E
            );
        }

        // Draw selection border above the image
        view.setForeground(borderDrawable);

        view.setPadding(0, 0, 0, 0);
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private LinearLayout createRow() {

        LinearLayout row =
                new LinearLayout(this);

        row.setOrientation(
                LinearLayout.HORIZONTAL
        );

        return row;
    }

    private LinearLayout.LayoutParams cardParams() {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        0,
                        -1,
                        1
                );

        params.setMargins(
                dp(5),
                dp(5),
                dp(5),
                dp(5)
        );

        return params;
    }

    private TextView createText(
            String value,
            float size,
            int color
    ) {

        TextView text =
                new TextView(this);

        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);

        return text;
    }

    private GradientDrawable rounded(
            int color,
            int radius
    ) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(color);

        drawable.setCornerRadius(
                dp(radius)
        );

        return drawable;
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