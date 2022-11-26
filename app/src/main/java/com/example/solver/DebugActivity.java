package com.example.solver;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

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
            Tester.fillNonogram(Integer.parseInt(editText.getText().toString()));
            Intent intent = new Intent(DebugActivity.this, SolverActivity.class);
            startActivity(intent);
        });
    }
}