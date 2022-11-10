package com.example.solver;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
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

    private void setupNonogramView() {
        NonogramBoardView nonoView = (NonogramBoardView) findViewById(R.id.nonogramBoard);
        nonoView.NUMMAX += 1;

        nonoView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setEditText(0);
            }
        });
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

        Button btnNext = (Button) findViewById(R.id.next);
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (change){
                    Var.removeZerosInNums();
                    nonoView.rebuildNUMMAX();
                    nonoView.invalidate();
                    Solver solver = new Solver(new NonogramBoard(Var.hor, Var.ver));
                    if (solver.checkFirstErrors()){
                        toast = Toast.makeText(PreSolverActivity.this, "Nonogram is invalid", Toast.LENGTH_SHORT);
                        toast.show();
                    } else {
                        btnNext.setText("Next");
                        change = false;
                    }
                    nonoView.deselect();
                } else {
                    Intent intent = new Intent(PreSolverActivity.this, SolverActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });

        Button btnScan = (Button) findViewById(R.id.scan);
        btnScan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(PreSolverActivity.this, PreCameraActivity.class);
                startActivity(intent);
                finish();
            }
        });

        /*Button btnEdit = (Button) findViewById(R.id.edit);
        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (nonoView.isNumSelected()){
                    int line = nonoView.selectedLine();
                    int pos = nonoView.selectedLinePosition();
                    Var.setNumInNums(nonoView.isNumHorizontal() ? Var.hor : Var.ver, Var.rand.nextInt(10), line, pos, nonoView.NUMMAX);
                    if ((nonoView.isNumHorizontal() ? Var.hor : Var.ver)[line].size() >= nonoView.NUMMAX) {
                        nonoView.NUMMAX++;
                        nonoView.selectedNumX++;
                        nonoView.selectedNumY++;
                    }
                }
                nonoView.invalidate();
            }
        });*/

        Button btnRemoveZeros = (Button) findViewById(R.id.remove);
        btnRemoveZeros.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                nonoView.removeSelectedNum();
                nonoView.rebuildNUMMAX();
                nonoView.invalidate();
            }
        });
    }

    private void setupEditText() {
        NonogramBoardView nonoView = (NonogramBoardView) findViewById(R.id.nonogramBoard);

        EditText editText = (EditText) findViewById(R.id.edit);
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                change();
                nonoView.setNumInNums(getEditText());
                nonoView.invalidate();
            }
        });
    }

    public void setEditText(int num){
        EditText editText = (EditText) findViewById(R.id.edit);
        editText.setText(num);
    }
    public int getEditText(){
        EditText editText = (EditText) findViewById(R.id.edit);
        int i;
        try {
            i = Integer.parseInt(String.valueOf(editText.getText()));
        }
        catch (Exception ignored){i = 0;}
        return i;
    }

    public void change(){
        change = true;
        Button btnNext = (Button) findViewById(R.id.next);
        btnNext.setText("Check");
    }
}