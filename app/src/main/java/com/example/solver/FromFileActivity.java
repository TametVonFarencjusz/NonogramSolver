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
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.gms.vision.text.TextBlock;
import com.google.android.gms.vision.text.TextRecognizer;

import org.opencv.android.BaseLoaderCallback;
import org.opencv.android.LoaderCallbackInterface;
import org.opencv.android.OpenCVLoader;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import solver.NonogramBoard;

public class FromFileActivity extends AppCompatActivity {
    Button buttonLoad;
    Button buttonNext;
    TextView textView;
    ImageView imageView;
    ImageView imageView2;

    List<Bitmap> bitList = new ArrayList<Bitmap>();
    int counter = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_from_file);

        buttonLoad = findViewById(R.id.load);
        buttonNext = findViewById(R.id.next);
        textView = findViewById(R.id.text);
        imageView = findViewById(R.id.imageView);
        imageView2 = findViewById(R.id.imageView2);

        /*buttonLoad.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 3);
        });*/

        buttonLoad.setOnClickListener(view -> {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(intent, 100);
        });

        buttonNext.setOnClickListener(view -> {
            if (!bitList.isEmpty()) {
                //textView.setText(Integer.toString(bitList.size()));
                if (counter < bitList.size()) {
                    //Canvas canvas = new Canvas(bitList.get(counter));
                    imageView.setImageBitmap(bitList.get(counter));
                    counter++;
                } else {
                    counter = 0;
                }
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d("R4-17P", "Result: " + String.valueOf((resultCode == RESULT_OK)));
        Log.d("R4-17P", "Data: " + String.valueOf((data != null)));

        if (resultCode == RESULT_OK && data != null) {
            try {
                Bitmap bitmap;
                if (requestCode == 3) {
                    Uri selectedImage = data.getData();
                    bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImage);
                } else {
                    bitmap = (Bitmap) (data.getExtras().get("data"));
                }
                //Scanner.GetFinalFrame(bitmap);

                TextRecognizer textRecognizer = new TextRecognizer.Builder(this).build();

                Matrix matrix = new Matrix();
                matrix.postRotate(0);

                Bitmap rotatedBitmapSource = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
                Bitmap rotatedBitmapOriginal = rotatedBitmapSource.copy(Bitmap.Config.ARGB_8888, true);
                Bitmap rotatedBitmap = rotatedBitmapSource.copy(Bitmap.Config.ARGB_8888, true);

                Scanner.convertToGrey(rotatedBitmap, rotatedBitmap);
                //Bitmap endBitmap = Scanner.GetFinalFrame(rotatedBitmap);

                Scanner.TEST(rotatedBitmap, bitList);

                //Draw

                //Image 2
                //rotatedBitmapOriginal = Scanner.convertToGrey(rotatedBitmapOriginal, rotatedBitmapOriginal);
                //Scanner.GetBetterFrame(rotatedBitmapOriginal, rotatedBitmapOriginal);
                //imageView2.setImageBitmap(rotatedBitmapOriginal);
            } catch (Exception e) {
                Log.d("R2D2", e.getMessage());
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