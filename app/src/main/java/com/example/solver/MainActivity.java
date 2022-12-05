package com.example.solver;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Objects;


public class MainActivity extends AppCompatActivity {
    Button buttonStart;
    Button buttonDebug;
    TextView textView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        buttonStart = findViewById(R.id.start);
        buttonDebug = findViewById(R.id.debug);
        textView = findViewById(R.id.title);

        setupButtons();
        setupText();

        Log.d("Gonk", "(happy beeping)");
    }

    private void setupText() {
        textView.setOnClickListener(view -> showAlert());
    }

    private void showAlert() {
        String str = "Author: " + Var.author + "\n" + "Version: " + Var.version;

        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setCancelable(true);
        builder.setTitle("INFO");
        builder.setMessage(str);

        //builder.setNegativeButton("Don't show again", (dialogInterface, i) -> showAgain = false);
        builder.setPositiveButton("OK", (dialogInterface, i) -> {
        });
        builder.show();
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