package com.example.solver;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class SolverActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_solver);

        setupButton();
    }

    private void setupButton() {
        NonogramBoardView nonoView = (NonogramBoardView) findViewById(R.id.nonogramBoard);

        Button btnBack = (Button) findViewById(R.id.back);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        Button btnNext = (Button) findViewById(R.id.next_step);
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                nonoView.NUMY += 1;
                nonoView.invalidate();
            }
        });

        Button btnPrev = (Button) findViewById(R.id.prev_step);
        btnPrev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                nonoView.NUMY -= 1;
                nonoView.invalidate();
            }
        });

        /*Button btnScan = (Button) findViewById(R.id.scan);
        btnScan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(PreSolverActivity.this, PreCameraActivity.class);
                startActivity(intent);
                finish();
            }
        });*/
    }
}