package com.designhome.ai;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class UploadActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 1001;

    private ImageView plotPreview;
    private LinearLayout emptyUploadView;
    private TextView replaceImage;
    private TextView continueButton;

    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(0xFF050505);
        getWindow().setNavigationBarColor(0xFF050505);

        setContentView(R.layout.activity_upload);

        FrameLayout uploadContainer = findViewById(R.id.uploadContainer);
        plotPreview = findViewById(R.id.plotPreview);
        emptyUploadView = findViewById(R.id.emptyUploadView);
        replaceImage = findViewById(R.id.replaceImage);
        continueButton = findViewById(R.id.continueButton);
        TextView skipButton = findViewById(R.id.skipButton);

        // Tap upload area
        uploadContainer.setOnClickListener(v -> openGallery());

        // Replace selected image
        replaceImage.setOnClickListener(v -> openGallery());

        // Continue
        continueButton.setOnClickListener(v -> {

            if (selectedImageUri == null) {
                return;
            }

            Intent intent = new Intent(
                    UploadActivity.this,
                    PlotDetailsActivity.class
            );

            // Pass selected image URI to the next screen.
            intent.putExtra(
                    "plot_image_uri",
                    selectedImageUri.toString()
            );

            startActivity(intent);
        });

        // Skip
        skipButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    UploadActivity.this,
                    PlotDetailsActivity.class
            );

            startActivity(intent);
        });
    }

    private void openGallery() {

        Intent intent = new Intent(
                Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        );

        intent.setType("image/*");

        startActivityForResult(intent, PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE
                && resultCode == RESULT_OK
                && data != null
                && data.getData() != null) {

            selectedImageUri = data.getData();

            plotPreview.setImageURI(selectedImageUri);

            emptyUploadView.setVisibility(View.GONE);
            plotPreview.setVisibility(View.VISIBLE);
            replaceImage.setVisibility(View.VISIBLE);

            // Enable Continue
            continueButton.setBackgroundResource(
                    R.drawable.primary_button
            );

            continueButton.setTextColor(0xFF050505);

            Toast.makeText(
                    this,
                    "Plot image selected",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}