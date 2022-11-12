package com.example.solver;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import solver.Field;
import solver.NonogramBoard;
import solver.Solver;
import solver.Step;

public class SolverActivity extends AppCompatActivity {
    Solver solver = new Solver(new NonogramBoard(Var.hor, Var.ver));
    int i = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_solver);
        solver.solve();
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
                i++;
                if (i >= solver.steps.size()) {
                    Step.clearingStep(Var.nonogramBoard);
                    i = solver.steps.size();
                    nonoView.clearStepLine();
                } else {
                    Step.nextStep(Var.nonogramBoard, solver.steps.get(i));
                    nonoView.setStepLine(solver.steps.get(i));
                }
                buttonEnable();
                nonoView.invalidate();
            }
        });

        Button btnPrev = (Button) findViewById(R.id.prev_step);
        btnPrev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i--;
                if (i <= -1) {
                    Var.nonogramBoard.clear();
                    i = -1;
                    nonoView.clearStepLine();
                } else {
                    Step.prevStep(Var.nonogramBoard, solver.steps.get(i));
                    nonoView.setStepLine(solver.steps.get(i));
                }
                buttonEnable();
                nonoView.invalidate();
            }
        });

        Button btnSolve = (Button) findViewById(R.id.solve);
        btnSolve.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Var.nonogramBoard.copy(solver.nonogram);
                i = solver.steps.size();
                nonoView.clearStepLine();
                buttonEnable();
                nonoView.invalidate();
            }
        });

        Button btnBegin = (Button) findViewById(R.id.begin);
        btnBegin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Var.nonogramBoard.clear();
                i = -1;
                nonoView.clearStepLine();
                buttonEnable();
                nonoView.invalidate();
            }
        });
    }

    private void buttonEnable() {
        Button btnBegin = (Button) findViewById(R.id.begin);
        Button btnSolve = (Button) findViewById(R.id.solve);
        Button btnPrev = (Button) findViewById(R.id.prev_step);
        Button btnNext = (Button) findViewById(R.id.next_step);
        if (i == -1) {
            btnPrev.setEnabled(false);
            btnBegin.setEnabled(false);
        } else {
            btnPrev.setEnabled(true);
            btnBegin.setEnabled(true);
        }
        if (i == solver.steps.size()) {
            btnNext.setEnabled(false);
            btnSolve.setEnabled(false);
        } else {
            btnNext.setEnabled(true);
            btnSolve.setEnabled(true);
        }
    }
}