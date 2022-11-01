package com.example.solver;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import org.opencv.android.CameraActivity;

public class PreCameraActivity extends AppCompatActivity {
    EditText widthET;
    EditText heightET;
    Toast toast;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pre_camera);

        setupButton();
        widthET = findViewById(R.id.widthET);
        heightET = findViewById(R.id.heightET);
        toast = Toast.makeText(PreCameraActivity.this, "", Toast.LENGTH_SHORT);
    }

    private void setupButton() {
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
                try{
                    //Var.Width = Integer.parseInt(String.valueOf(widthET.getText()));
                    //Var.Height = Integer.parseInt(String.valueOf(heightET.getText()));
                    //if (Var.Width <= 0 || Var.Height <= 0) throw new Exception("0");

                    //Toast.makeText(PreCameraActivity.this, "Height: " + heightET.getText(), Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(PreCameraActivity.this, ScanCameraActivity.class);
                    startActivity(intent);
                    finish();
                } catch (Exception e){
                    if (e.getMessage() == "0"){
                        toast.setText("Width and Height must be greater than 0");
                        toast.show();
                    } else {
                        toast.setText("Width and Height not set");
                        toast.show();
                    }
                }
            }
        });
    }
}