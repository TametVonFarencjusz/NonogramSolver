package com.example.solver;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import solver.NonogramBoard;
import solver.Solver;

public class PreSolverActivity extends AppCompatActivity {
    Toast toast;
    boolean change = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pre_solver);

        setupButton();
        setupEditText();
        setupNonogramView();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupNonogramView() {
        NonogramBoardView nonoView = findViewById(R.id.nonogramBoard);
        nonoView.NUMMAX += 1;

        nonoView.setOnTouchListener((view, motionEvent) -> {
            view.onTouchEvent(motionEvent);
            setEditText("");
            setRemoveButton(!nonoView.getSelectedNum().isEmpty());
            return true;
        });

    }

    private void setupButton() {
        NonogramBoardView nonoView = findViewById(R.id.nonogramBoard);

        Button btnBack = findViewById(R.id.back);
        btnBack.setOnClickListener(view -> finish());

        Button btnNext = findViewById(R.id.next);
        btnNext.setOnClickListener(view -> {
            if (change) {
                Var.removeZerosInNums();
                nonoView.rebuildNUMMAX();
                nonoView.invalidate();
                Solver solver = new Solver(new NonogramBoard(Var.hor, Var.ver));
                if (solver.checkFirstErrors()) {
                    toast = Toast.makeText(PreSolverActivity.this, "Nonogram is invalid", Toast.LENGTH_SHORT);
                    toast.show();
                } else {
                    btnNext.setText(R.string.next);
                    change = false;
                }
                nonoView.deselect();
            } else {
                Intent intent = new Intent(PreSolverActivity.this, SolverActivity.class);
                startActivity(intent);
                finish();
            }
        });

        Button btnScan = findViewById(R.id.scan);
        btnScan.setOnClickListener(view -> {
            Intent intent = new Intent(PreSolverActivity.this, PreCameraActivity.class);
            startActivity(intent);
            finish();
        });

        Button btnRemove = findViewById(R.id.remove);
        btnRemove.setOnClickListener(view -> {
            nonoView.removeSelectedNum();
            nonoView.rebuildNUMMAX();
            change();
            setRemoveButton(false);
            nonoView.invalidate();
        });
        setRemoveButton(false);
    }

    private void setupEditText() {
        NonogramBoardView nonoView = findViewById(R.id.nonogramBoard);

        EditText editText = findViewById(R.id.edit);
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
                    if (nonoView.selectedNumX != -1 && nonoView.selectedNumY != -1) setRemoveButton(true);
                    change();
                    nonoView.setNumInNums(getEditText());
                    nonoView.invalidate();
                }
            }
        });
    }

    public void setEditText(String num) {
        EditText editText = findViewById(R.id.edit);
        editText.setText(num);
        //editText.requestFocus();
    }

    public int getEditText() {
        EditText editText = findViewById(R.id.edit);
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
        Button btnNext = findViewById(R.id.next);
        btnNext.setText(R.string.check);
    }

    public void setRemoveButton(boolean active) {
        Button btnRemove = findViewById(R.id.remove);
        btnRemove.setEnabled(active);
    }
}