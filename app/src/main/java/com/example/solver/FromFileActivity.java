package com.example.solver;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.util.SparseArray;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.gms.vision.Frame;
import com.google.android.gms.vision.text.TextBlock;
import com.google.android.gms.vision.text.TextRecognizer;

import org.opencv.android.BaseLoaderCallback;
import org.opencv.android.LoaderCallbackInterface;
import org.opencv.android.OpenCVLoader;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import solver.NonogramBoard;

public class FromFileActivity extends AppCompatActivity {
    Button buttonLoad;
    TextView textView;
    ImageView imageView;
    ImageView imageView2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_from_file);

        buttonLoad = findViewById(R.id.load);
        textView = findViewById(R.id.text);
        imageView = findViewById(R.id.imageView);
        imageView2 = findViewById(R.id.imageView2);

        buttonLoad.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 3);
        });

        /*Button buttonBack = findViewById(R.id.back);
        buttonBack.setOnClickListener(view -> finish());*/

        /*Button buttonRotate = findViewById(R.id.rotate);
        buttonRotate.setOnClickListener(view -> finish());

        Button buttonMirror = findViewById(R.id.mirror);
        buttonMirror.setOnClickListener(view -> finish());*/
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
                //Scanner.GetFinalFrame(bitmap);

                TextRecognizer textRecognizer = new TextRecognizer.Builder(this).build();

                Matrix matrix = new Matrix();
                matrix.postRotate(0);

                Bitmap rotatedBitmapSource = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
                Bitmap rotatedBitmapOriginal = rotatedBitmapSource.copy(Bitmap.Config.ARGB_8888, true);
                Bitmap rotatedBitmap = rotatedBitmapSource.copy(Bitmap.Config.ARGB_8888, true);

                Scanner.convertToGrey(rotatedBitmap, rotatedBitmap);
                //Bitmap endBitmap = Scanner.GetFinalFrame(rotatedBitmap);
                Bitmap[] bitArr = new Bitmap[1];
                List<Integer>[] cords = Scanner.GetFinalFrame(rotatedBitmap, bitArr);
                rotatedBitmap = bitArr[0];

                List<List<Integer>>[] numList = Scanner.getNums(rotatedBitmap, cords, this);

                //rotatedBitmap = Scanner.test(rotatedBitmap, cords, this);

/*                String str = "NUM1 " + cords[0].size() + " " + cords[1].size() + "\n";
                for (List<Integer> list : numList[0]) {
                    for (int num : list) {
                        str += Integer.toString(num);
                    }
                    str += "\n";
                }
                str += "\n";
                str += "NUM2";
                for (List<Integer> list : numList[1]) {
                    for (int num : list) {
                        str += Integer.toString(num);
                    }
                    str += "\n";
                }
                textView.setText(str);*/

                if (!numList[0].isEmpty() && !numList[1].isEmpty()) {
                    List<Integer>[] vnum = new List[numList[0].size()];
                    vnum = numList[0].toArray(vnum);
                    List<Integer>[] hnum = new List[numList[1].size()];
                    hnum = numList[1].toArray(hnum);

                    Intent intent = new Intent(FromFileActivity.this, PreSolverActivity.class);
                    Var.hor = hnum;
                    Var.ver = vnum;
                    Var.nonogramBoard = new NonogramBoard(hnum, vnum);
                    Var.width = 5;
                    Var.height = 5;
                    //Var.blankNonogram();
                    startActivity(intent);
                    finish();
                    return;
                }

                //Scanner.clearDetectedNumbers(textBlockList);

                //Draw
                /*Canvas canvas = new Canvas(rotatedBitmap);
                StringBuilder str = new StringBuilder();
                for (TextBlock textBlock : textBlockList) {
                    str.append(textBlock.getValue()).append("\n");
                    Scanner.drawRectangle(canvas, textBlock.getCornerPoints()[0], textBlock.getCornerPoints()[2]);
                }*/

                imageView.setImageBitmap(rotatedBitmap);
                //Image 2
                rotatedBitmapOriginal = Scanner.convertToGrey(rotatedBitmapOriginal, rotatedBitmapOriginal);
                Scanner.GetBetterFrame(rotatedBitmapOriginal, rotatedBitmapOriginal);
                //imageView2.setImageBitmap(rotatedBitmapOriginal);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

   /* private void setupButton() {
        Button btnBack = findViewById(R.id.back);
        btnBack.setOnClickListener(view -> finish());

        Button btnNext = findViewById(R.id.next);
        btnNext.setOnClickListener(view -> {
            try {
                Intent intent = new Intent(FromFileActivity.this, PreSolverActivity.class);
                startActivity(intent);
                finish();
            } catch (Exception e) {
                if (Objects.equals(e.getMessage(), "0")) {
                    toast.setText("Width and Height must be greater than 0");
                    toast.show();
                } else {
                    toast.setText("Width and Height not set");
                    toast.show();
                }
            }
        });*/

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