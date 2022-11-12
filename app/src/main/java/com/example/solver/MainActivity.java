package com.example.solver;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupButton();
    }

    private void setupButton() {
        Button btn = findViewById(R.id.scan);
        btn.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, PreCameraActivity.class);
            startActivity(intent);
        });
        Button btnFile = findViewById(R.id.files);
        btnFile.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, FromFileActivity.class);
            startActivity(intent);
        });
        Button btnDebug = findViewById(R.id.debug);
        btnDebug.setOnClickListener(view -> {
            Var.fillNonogram();
            Intent intent = new Intent(MainActivity.this, SolverActivity.class);
            startActivity(intent);
        });
    }
}