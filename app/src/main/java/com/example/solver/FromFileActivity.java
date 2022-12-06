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

import com.google.mlkit.vision.text.Text;

import org.opencv.android.BaseLoaderCallback;
import org.opencv.android.LoaderCallbackInterface;
import org.opencv.android.OpenCVLoader;

import java.util.ArrayList;
import java.util.List;

public class FromFileActivity extends AppCompatActivity {
    Button buttonLoad;
    Button buttonScan;
    Button buttonNext;
    Button buttonPrev;
    TextView textView;
    ImageView imageView;
    //ImageView imageView2;

    List<Bitmap> bitList = new ArrayList<Bitmap>();
    int counter = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_from_file);

        buttonLoad = findViewById(R.id.load);
        buttonScan = findViewById(R.id.scan);
        buttonNext = findViewById(R.id.next);
        buttonPrev = findViewById(R.id.prev);
        textView = findViewById(R.id.text);
        imageView = findViewById(R.id.imageView);
        //imageView2 = findViewById(R.id.imageView2);

        buttonLoad.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 3);
        });

        buttonScan.setOnClickListener(view -> {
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
                    imageView.setImageBitmap(bitList.get(counter));
                }
            }
        });

        buttonPrev.setOnClickListener(view -> {
            if (!bitList.isEmpty()) {
                //textView.setText(Integer.toString(bitList.size()));
                if (counter > 0) {
                    //Canvas canvas = new Canvas(bitList.get(counter));
                    counter--;
                    imageView.setImageBitmap(bitList.get(counter));
                } else {
                    counter = bitList.size() - 1;
                    imageView.setImageBitmap(bitList.get(counter));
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

                Matrix matrix = new Matrix();
                matrix.postRotate(0);

                Bitmap rotatedBitmapSource = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
                //Bitmap rotatedBitmapOriginal = rotatedBitmapSource.copy(Bitmap.Config.ARGB_8888, true);
                Bitmap rotatedBitmap = rotatedBitmapSource.copy(Bitmap.Config.ARGB_8888, true);
                Bitmap rotatedBitmap2 = rotatedBitmapSource.copy(Bitmap.Config.ARGB_8888, true);
                Bitmap rotatedBitmap3 = rotatedBitmapSource.copy(Bitmap.Config.ARGB_8888, true);


                //TextRecognizer textRecognizer = new TextRecognizer.Builder(this).build();
                //Green Rectangle
                Canvas canvasGreen = new Canvas(rotatedBitmap3);


                /*Frame frameGreen = new Frame.Builder().setBitmap(rotatedBitmap).build();
                SparseArray<Text.TextBlock> textBlockSpareArrayGreen = textRecognizer.detect(frameGreen);
                List<Text.Element> listEle = Scanner.toElementList(Scanner.SparseArrayToList(textBlockSpareArrayGreen));
                for (Element element : listEle) {
                    Scanner.drawBorderRectangle(canvasGreen, element.getCornerPoints()[0], element.getCornerPoints()[2]);
                }*/
                bitList.add(rotatedBitmapSource.copy(Bitmap.Config.ARGB_8888, true));

                List<Text.Element> listEle = Scanner.ScanImage(rotatedBitmap);
                for (Text.Element element : listEle) {
                    Scanner.drawBorderRectangle(canvasGreen, element.getCornerPoints()[0], element.getCornerPoints()[2]);
                }

                Scanner.convertToGrey(rotatedBitmap, rotatedBitmap);
                //Bitmap endBitmap = Scanner.GetFinalFrame(rotatedBitmap);
                bitList.add(rotatedBitmap3);
                Scanner.TEST(rotatedBitmap, bitList, listEle);

                Bitmap[] bitArr = new Bitmap[2];
                List<Integer>[] cords = Scanner.GetFinalFrame(rotatedBitmap, bitArr, listEle);
                //rotatedBitmap = bitArr[0];


                Scanner.getNumBitmap(rotatedBitmap2, cords, bitList);
                Scanner.getNumBitmap2(rotatedBitmap2, cords, bitList, this);


                /*List<List<Integer>>[] numList = Scanner.getNums(rotatedBitmap, cords, this);
                if (!numList[0].isEmpty() && !numList[1].isEmpty()) {
                    List<Integer>[] vnum = new List[numList[0].size()];
                    vnum = numList[0].toArray(vnum);
                    List<Integer>[] hnum = new List[numList[1].size()];
                    hnum = numList[1].toArray(hnum);

                    Var.hor = hnum;
                    Var.ver = vnum;
                    Var.betterNonogram();
                    Var.nonogramBoard = new NonogramBoard(hnum, vnum);
                }*/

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