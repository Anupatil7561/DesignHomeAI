package com.designhome.ai;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(0xFF050505);
        getWindow().setNavigationBarColor(0xFF050505);

        setContentView(R.layout.activity_home);

        View startButton = findViewById(R.id.startDesigningButton);

        startButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    UploadActivity.class
            );

            startActivity(intent);

        });
    }
}