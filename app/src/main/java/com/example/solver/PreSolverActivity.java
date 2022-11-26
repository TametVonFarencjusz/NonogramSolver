package com.example.solver;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;

import solver.NonogramBoard;
import solver.Solver;

public class PreSolverActivity extends AppCompatActivity {
    boolean change = false;

    NonogramBoardView nonogramView;
    Button buttonBack;
    Button buttonNext;
    Button buttonScan;
    Button buttonRemove;
    EditText editText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pre_solver);

        nonogramView = findViewById(R.id.nonogramBoard);
        buttonBack = findViewById(R.id.back);
        buttonNext = findViewById(R.id.next);
        buttonScan = findViewById(R.id.scan);
        buttonRemove = findViewById(R.id.remove);
        editText = findViewById(R.id.edit);

        setupButtons();
        setupEditText();
        setupNonogramView();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupNonogramView() {
        nonogramView.NUMMAX += 1;
        nonogramView.setOnTouchListener((view, motionEvent) -> {
            view.onTouchEvent(motionEvent);
            editText.setText("");
            buttonRemove.setEnabled(!nonogramView.getSelectedNum().isEmpty());
            return true;
        });
    }

    private void setupButtons() {
        buttonBack.setOnClickListener(view -> finish());
        buttonNext.setOnClickListener(view -> {
            if (change) {
                Var.removeZerosInNums();
                nonogramView.rebuildNUMMAX();
                nonogramView.invalidate();
                Solver solver = new Solver(new NonogramBoard(Var.hor, Var.ver));
                int error = solver.getFirstErrors();
                if (error > 0) {
                    showAlertInfo(error);
                } else {
                    buttonNext.setText(R.string.next);
                    change = false;
                }
                nonogramView.deselect();
            } else {
                Intent intent = new Intent(PreSolverActivity.this, SolverActivity.class);
                startActivity(intent);
                finish();
            }
        });

        buttonScan.setOnClickListener(view -> {
            Intent intent = new Intent(PreSolverActivity.this, PreCameraActivity.class);
            startActivity(intent);
            finish();
        });

        buttonRemove.setOnClickListener(view -> {
            nonogramView.removeSelectedNum();
            nonogramView.rebuildNUMMAX();
            change();
            buttonRemove.setEnabled(false);
            nonogramView.invalidate();
        });
        buttonRemove.setEnabled(false);
    }

    private void setupEditText() {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (!String.valueOf(editable).isEmpty()) {
                    if (nonogramView.selectedNumX != -1 && nonogramView.selectedNumY != -1)
                        buttonRemove.setEnabled(true);
                    change();
                    nonogramView.setNumInNums(getEditText());
                    nonogramView.invalidate();
                }
            }
        });
    }

    private void showAlertInfo(int error) {
        AlertDialog.Builder builder = new AlertDialog.Builder(PreSolverActivity.this);
        builder.setCancelable(true);
        builder.setTitle("INFO");
        builder.setMessage(Var.getErrorMessage(error));
        builder.setPositiveButton("OK", (dialogInterface, i) -> {
        });
        builder.show();
    }

    public int getEditText() {
        int i;
        try {
            i = Integer.parseInt(String.valueOf(editText.getText()));
        } catch (Exception ignored) {
            i = 0;
        }
        return i;
    }

    public void change() {
        change = true;
        buttonNext.setText(R.string.check);
    }
}