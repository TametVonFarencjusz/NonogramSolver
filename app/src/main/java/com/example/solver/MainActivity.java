package com.example.solver;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {
    Button buttonStart;
    Button buttonDebug;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        buttonStart = findViewById(R.id.start);
        buttonDebug = findViewById(R.id.debug);

        setupButtons();

        Log.d("Gonk", "(happy beeping)");
    }

    private void setupButtons() {
        buttonStart.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, PreCameraActivity.class);
            startActivity(intent);
        });
        buttonDebug.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, DebugActivity.class);
            startActivity(intent);
        });
    }
}