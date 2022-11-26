package com.example.solver;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {
    Button buttonScan;
    Button buttonFile;
    Button buttonDebug;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        buttonScan = findViewById(R.id.scan);
        buttonFile = findViewById(R.id.files);
        buttonDebug = findViewById(R.id.debug);

        setupButtons();
    }

    private void setupButtons() {
        buttonScan.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, PreCameraActivity.class);
            startActivity(intent);
        });
        buttonFile.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, FromFileActivity.class);
            startActivity(intent);
        });
        buttonDebug.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, DebugActivity.class);
            startActivity(intent);
        });
    }
}