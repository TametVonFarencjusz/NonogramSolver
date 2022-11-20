package com.example.solver;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;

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
        NonogramBoardView nonoView = findViewById(R.id.nonogramBoard);

        Button btnBack = findViewById(R.id.back);
        btnBack.setOnClickListener(view -> finish());

        Button btnNext = findViewById(R.id.next_step);
        btnNext.setOnClickListener(view -> {
            i++;
            if (i >= solver.steps.size() + solver.stepsSCP.size()) { //
                Step.clearingStep(Var.nonogramBoard);
                i = solver.steps.size() + solver.stepsSCP.size();
                nonoView.clearStepLine();
            } else if (i >= solver.steps.size()) { //
                Step.nextStep(Var.nonogramBoard, solver.stepsSCP.get(i-solver.steps.size()));
                nonoView.setStepLine(solver.stepsSCP.get(i-solver.steps.size()));
            } else {
                Step.nextStep(Var.nonogramBoard, solver.steps.get(i));
                nonoView.setStepLine(solver.steps.get(i));
            }
            buttonEnable();
            nonoView.invalidate();
        });

        Button btnPrev = findViewById(R.id.prev_step);
        btnPrev.setOnClickListener(view -> {
            i--;
            if (i <= -1) {
                Var.nonogramBoard.clear();
                i = -1;
                nonoView.clearStepLine();
            } else if (i >= solver.steps.size()){
                Step.prevStep(Var.nonogramBoard, solver.stepsSCP.get(i-solver.steps.size()));
                nonoView.setStepLine(solver.stepsSCP.get(i-solver.steps.size()));
            }
            else {
                Step.prevStep(Var.nonogramBoard, solver.steps.get(i));
                nonoView.setStepLine(solver.steps.get(i));
            }
            buttonEnable();
            nonoView.invalidate();
        });

        Button btnSolve = findViewById(R.id.solve);
        btnSolve.setOnClickListener(view -> {
            Var.nonogramBoard.copy(solver.nonogram);
            i = solver.steps.size() + solver.stepsSCP.size() - 1;
            nonoView.clearStepLine();
            buttonEnable();
            nonoView.invalidate();
        });

        Button btnBegin = findViewById(R.id.begin);
        btnBegin.setOnClickListener(view -> {
            Var.nonogramBoard.clear();
            i = -1;
            nonoView.clearStepLine();
            buttonEnable();
            nonoView.invalidate();
        });
    }

    private void buttonEnable() {
        Button btnBegin = findViewById(R.id.begin);
        Button btnSolve = findViewById(R.id.solve);
        Button btnPrev = findViewById(R.id.prev_step);
        Button btnNext = findViewById(R.id.next_step);
        if (i == -1) {
            btnPrev.setEnabled(false);
            btnBegin.setEnabled(false);
        } else {
            btnPrev.setEnabled(true);
            btnBegin.setEnabled(true);
        }
        if (i >= solver.steps.size() + solver.stepsSCP.size()) {
            btnNext.setEnabled(false);
            btnSolve.setEnabled(false);
        } else {
            btnNext.setEnabled(true);
            btnSolve.setEnabled(true);
        }
    }
}