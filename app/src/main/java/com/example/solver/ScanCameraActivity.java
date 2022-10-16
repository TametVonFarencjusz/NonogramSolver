package com.example.solver;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.SurfaceView;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import org.opencv.android.BaseLoaderCallback;
import org.opencv.android.CameraActivity;
import org.opencv.android.CameraBridgeViewBase;
import org.opencv.android.LoaderCallbackInterface;
import org.opencv.android.OpenCVLoader;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint;
import org.opencv.core.Point;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;

import java.util.Collections;
import java.util.List;

public class ScanCameraActivity extends CameraActivity {
    private CameraBridgeViewBase mOpenCvCameraView;

    private BaseLoaderCallback mLoaderCallback = new BaseLoaderCallback(this){
        @Override
        public void onManagerConnected(int status){
            switch (status){
                case LoaderCallbackInterface.SUCCESS:
                    mOpenCvCameraView.enableView();
                    Log.v("OpenCV_LOG", "Camera Active");
                    break;
                default:
                    super.onManagerConnected(status);
                    break;
            }
        }
    };

    @Override
    protected List<?extends CameraBridgeViewBase> getCameraViewList(){
        return Collections.singletonList(mOpenCvCameraView);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        //setContentView(R.layout.activity_second);
        setContentView(R.layout.activity_scan_camera);

        mOpenCvCameraView = (CameraBridgeViewBase) findViewById(R.id.camera_view);
        mOpenCvCameraView.setVisibility(SurfaceView.VISIBLE);
        mOpenCvCameraView.setCvCameraViewListener(cvCameraViewListener);
        //mOpenCvCameraView.setCameraIndex(1);      //Change camera

        setupButton();
    }

    private void setupButton() {
        Button btnBack = (Button) findViewById(R.id.back);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        Button btnNext = (Button) findViewById(R.id.temp);
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ScanCameraActivity.this, PreSolverActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private CameraBridgeViewBase.CvCameraViewListener2 cvCameraViewListener = new CameraBridgeViewBase.CvCameraViewListener2() {
        @Override
        public void onCameraViewStarted(int width, int height) {

        }

        @Override
        public void onCameraViewStopped() {

        }

        @Override
        public Mat onCameraFrame(CameraBridgeViewBase.CvCameraViewFrame inputFrame) {
            Mat mat_rgba = inputFrame.rgba();
            Mat mat_gray = inputFrame.gray();

            Mat rotImage = Imgproc.getRotationMatrix2D(new Point(mat_rgba.cols() / 2,
                    mat_rgba.rows() / 2), 270, 1.0);
            Imgproc.warpAffine(mat_rgba, mat_rgba, rotImage, mat_rgba.size());
            Imgproc.warpAffine(mat_gray, mat_gray, rotImage, mat_gray.size());

            //MatOfPoint corners = new MatOfPoint();
            //Imgproc.goodFeaturesToTrack(input_gray, corners, 100, 0.01, 10, new Mat(), 3, false, 0.04);
            //Point[] cornersArr = corners.toArray();

            /*for(int i=0; i<corners.rows(); i++){
                Imgproc.circle(input_rgba, cornersArr[i], 10, new Scalar(0,255,0), 2);
            }*/

            //Core.rotate(input_rgba, input_rgba, ROTATE_90_CLOCKWISE);
            //Core.flip(input_gray, input_rgba, 0);
            //Core.transpose(input_rgba2, input_rgba2);
            //Core.flip(input_rgba, input_rgba, 0);

            return mat_rgba;
        }
    };

    @Override
    public void onPause(){
        super.onPause();
        if (mOpenCvCameraView != null){
            mOpenCvCameraView.disableView();
        }
    }

    @Override
    public void onResume(){
        super.onResume();
        if (!OpenCVLoader.initDebug())
        {
            Log.d("OpenCV_LOG", "OpenCV don't works!");
            OpenCVLoader.initAsync(OpenCVLoader.OPENCV_VERSION,this, mLoaderCallback);
        } else {
            mLoaderCallback.onManagerConnected(LoaderCallbackInterface.SUCCESS);
        }
    }

    @Override
    public void onDestroy(){
        super.onDestroy();
        if (mOpenCvCameraView != null){
            mOpenCvCameraView.disableView();
        }
    }
}