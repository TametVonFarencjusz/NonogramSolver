package com.example.solver;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import solver.NonogramBoard;
import solver.Solver;
import solver.Step;

public class SolverActivity extends AppCompatActivity {
    Solver solver = new Solver(new NonogramBoard(Var.hor, Var.ver));
    int i = -1;

    NonogramBoardView nonoView;
    Button buttonBack;
    Button buttonNext;
    Button buttonSolve;
    Button buttonBegin;
    Button buttonPrev;
    Button buttonInfo;

    boolean showAgain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_solver);

        nonoView = findViewById(R.id.nonogramBoard);
        buttonBack = findViewById(R.id.back);
        buttonNext = findViewById(R.id.next_step);
        buttonSolve = findViewById(R.id.solve);
        buttonBegin = findViewById(R.id.begin);
        buttonPrev = findViewById(R.id.prev_step);
        buttonInfo = findViewById(R.id.info);

        showAgain = true;

        solver.solve();
        showAlertInfo();
        setupButtons();
    }

    private void showAlertInfo() {
        AlertDialog.Builder builder = new AlertDialog.Builder(SolverActivity.this);
        builder.setCancelable(true);
        builder.setTitle("SOLUTION INFO");
        builder.setMessage(Var.getInfoMessage(solver));

        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {

            }
        });
        builder.show();
    }

    private void showAlert() {
        AlertDialog.Builder builder = new AlertDialog.Builder(SolverActivity.this);
        builder.setCancelable(true);
        builder.setTitle("INFO");
        builder.setMessage("All next steps were generated in non-trivial way!");

        builder.setNegativeButton("Don't show again", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                showAgain = false;
            }
        });
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {

            }
        });
        builder.show();
    }

    private void setupButtons() {
        buttonBack.setOnClickListener(view -> finish());
        buttonNext.setOnClickListener(view -> {
            i++;
            if (i >= solver.steps.size() + solver.stepsSCP.size()) { //
                Step.clearingStep(Var.nonogramBoard);
                i = solver.steps.size() + solver.stepsSCP.size();
                nonoView.clearStepLine();
            } else if (i >= solver.steps.size()) { //
                Step.nextStep(Var.nonogramBoard, solver.stepsSCP.get(i-solver.steps.size()));
                nonoView.setStepLine(solver.stepsSCP.get(i-solver.steps.size()));
                if (showAgain && i == solver.steps.size()) showAlert();
            } else {
                Step.nextStep(Var.nonogramBoard, solver.steps.get(i));
                nonoView.setStepLine(solver.steps.get(i));
            }
            buttonEnable();
            nonoView.invalidate();
        });

        buttonPrev.setOnClickListener(view -> {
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

        buttonSolve.setOnClickListener(view -> {
            Var.nonogramBoard.copy(solver.nonogram);
            i = solver.steps.size() + solver.stepsSCP.size();
            nonoView.clearStepLine();
            buttonEnable();
            nonoView.invalidate();
        });

        buttonBegin.setOnClickListener(view -> {
            Var.nonogramBoard.clear();
            i = -1;
            nonoView.clearStepLine();
            buttonEnable();
            nonoView.invalidate();
        });

        buttonInfo.setOnClickListener(view -> {
            showAlertInfo();
        });
    }

    private void buttonEnable() {
        if (i == -1) {
            buttonPrev.setEnabled(false);
            buttonBegin.setEnabled(false);
        } else {
            buttonPrev.setEnabled(true);
            buttonBegin.setEnabled(true);
        }
        if (i >= solver.steps.size() + solver.stepsSCP.size()) {
            buttonNext.setEnabled(false);
            buttonSolve.setEnabled(false);
        } else {
            buttonNext.setEnabled(true);
            buttonSolve.setEnabled(true);
        }
    }
}