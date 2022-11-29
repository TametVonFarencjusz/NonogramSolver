package com.example.solver;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.vision.text.TextRecognizer;

import org.opencv.android.BaseLoaderCallback;
import org.opencv.android.LoaderCallbackInterface;
import org.opencv.android.OpenCVLoader;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import solver.NonogramBoard;

public class PreCameraActivity extends AppCompatActivity {
    EditText widthET;
    EditText heightET;
    Toast toast;
    Button buttonBack;
    Button buttonScan;
    Button buttonLoad;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pre_camera);

        buttonBack = findViewById(R.id.back);
        buttonScan = findViewById(R.id.scan);
        buttonLoad = findViewById(R.id.load);


        setupButtons();
        widthET = findViewById(R.id.widthET);
        heightET = findViewById(R.id.heightET);
        toast = Toast.makeText(PreCameraActivity.this, "", Toast.LENGTH_SHORT);
    }

    private void showAlert(Exception e) {
        String str = "";
        if (Objects.equals(e.getMessage(), "0")) {
            str = "Width and Height must be greater than 0";
        } else {
            str = "Width or Height not set";
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(PreCameraActivity.this);
        builder.setCancelable(true);
        builder.setTitle("INFO");
        builder.setMessage(str);

        //builder.setNegativeButton("Don't show again", (dialogInterface, i) -> showAgain = false);
        builder.setPositiveButton("OK", (dialogInterface, i) -> {
        });
        builder.show();
    }

    private void setupButtons() {
        buttonBack.setOnClickListener(view -> finish());
        buttonScan.setOnClickListener(view -> {
            try {
                Var.width = Integer.parseInt(String.valueOf(widthET.getText()));
                Var.height = Integer.parseInt(String.valueOf(heightET.getText()));
                if (Var.width <= 0 || Var.height <= 0) throw new Exception("0");
                Intent intent = new Intent(PreCameraActivity.this, ScanCameraActivity.class);
                startActivity(intent);
            } catch (Exception e) {
                showAlert(e);
            }
        });
        buttonLoad.setOnClickListener(view -> {
            try {
                Var.width = Integer.parseInt(String.valueOf(widthET.getText()));
                Var.height = Integer.parseInt(String.valueOf(heightET.getText()));
                if (Var.width <= 0 || Var.height <= 0) throw new Exception("0");
                //Intent intent = new Intent(PreCameraActivity.this, FromFileActivity.class);
                //startActivity(intent);
                //finish();
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, 3);
            } catch (Exception e) {
                showAlert(e);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri selectedImage = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(
                        this.getContentResolver(),
                        selectedImage);

                Matrix matrix = new Matrix();
                matrix.postRotate(0);

                Bitmap rotatedBitmapSource = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
                Bitmap rotatedBitmap = rotatedBitmapSource.copy(Bitmap.Config.ARGB_8888, true);

                Scanner.convertToGrey(rotatedBitmap, rotatedBitmap);
                Bitmap[] bitArr = new Bitmap[1];
                List<Integer>[] cords = Scanner.GetFinalFrame(rotatedBitmap, bitArr);
                rotatedBitmap = bitArr[0];

                List<List<Integer>>[] numList = Scanner.getNums(rotatedBitmap, cords, this);

                if (!numList[0].isEmpty() && !numList[1].isEmpty()) {
                    List<Integer>[] vnum = new List[numList[0].size()];
                    vnum = numList[0].toArray(vnum);
                    List<Integer>[] hnum = new List[numList[1].size()];
                    hnum = numList[1].toArray(hnum);

                    Intent intent = new Intent(PreCameraActivity.this, PreSolverActivity.class);
                    Var.hor = hnum;
                    Var.ver = vnum;
                    Var.nonogramBoard = new NonogramBoard(hnum, vnum);
                    startActivity(intent);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private final BaseLoaderCallback mLoaderCallback = new BaseLoaderCallback(this) {
        @Override
        public void onManagerConnected(int status) {
            if (status == LoaderCallbackInterface.SUCCESS) {
                //mOpenCvCameraView.enableView();
                Log.v("OpenCV_LOG", "Camera Active");
            } else {
                super.onManagerConnected(status);
            }
        }
    };

    @Override
    public void onResume() {
        super.onResume();
        if (!OpenCVLoader.initDebug()) {
            Log.d("OpenCV_LOG", "OpenCV don't works!");
            OpenCVLoader.initAsync(OpenCVLoader.OPENCV_VERSION, this, mLoaderCallback);
        } else {
            mLoaderCallback.onManagerConnected(LoaderCallbackInterface.SUCCESS);
        }
    }
}