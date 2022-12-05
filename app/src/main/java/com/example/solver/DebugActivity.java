package com.example.solver;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

public class DebugActivity extends AppCompatActivity {
    EditText editText;
    Button button;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_debug);

        editText = findViewById(R.id.edit);
        button = findViewById(R.id.button);

        button.setOnClickListener(view -> {
            int magicNumber = Integer.parseInt(editText.getText().toString());
            if (magicNumber >= 96 && magicNumber <= 99) {
                if (magicNumber == 96) {
                    Var.width = 5;
                    Var.height = 5;
                } else if (magicNumber == 97) {
                    Var.width = 10;
                    Var.height = 10;
                } else if (magicNumber == 98) {
                    Var.width = 20;
                    Var.height = 20;
                } else if (magicNumber == 99) {
                    Var.width = 3;
                    Var.height = 5;
                }
                Intent intent = new Intent(DebugActivity.this, FromFileActivity.class);
                startActivity(intent);
            } else {
                if (Tester.fillNonogram(magicNumber)) {
                    Intent intent = new Intent(DebugActivity.this, SolverActivity.class);
                    startActivity(intent);
                }
            }
        });
    }
}