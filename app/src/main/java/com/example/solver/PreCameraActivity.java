package com.example.solver;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.Objects;

public class PreCameraActivity extends AppCompatActivity {
    EditText widthET;
    EditText heightET;
    Toast toast;

    Button buttonBack;
    Button buttonNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pre_camera);

        buttonBack = findViewById(R.id.back);
        buttonNext = findViewById(R.id.next);

        setupButtons();
        widthET = findViewById(R.id.widthET);
        heightET = findViewById(R.id.heightET);
        toast = Toast.makeText(PreCameraActivity.this, "", Toast.LENGTH_SHORT);
    }

    private void setupButtons() {
        buttonBack.setOnClickListener(view -> finish());
        buttonNext.setOnClickListener(view -> {
            try {
                Var.width = Integer.parseInt(String.valueOf(widthET.getText()));
                Var.height = Integer.parseInt(String.valueOf(heightET.getText()));
                if (Var.width <= 0 || Var.height <= 0) throw new Exception("0");
                Intent intent = new Intent(PreCameraActivity.this, ScanCameraActivity.class);
                startActivity(intent);
                finish();
            } catch (Exception e) {
                if (Objects.equals(e.getMessage(), "0")) {
                    toast.setText("Width and Height must be greater than 0");
                    toast.show();
                } else {
                    toast.setText("Width and Height not set");
                    toast.show();
                }
            }
        });
    }
}