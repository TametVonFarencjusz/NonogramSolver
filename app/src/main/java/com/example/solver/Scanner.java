package com.example.solver;

import org.opencv.android.CameraBridgeViewBase;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint;
import org.opencv.core.Point;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;

public class Scanner {
    public static void ScanForNonogram(Mat frame) {

    }

    public static Mat GetFinalFrame(CameraBridgeViewBase.CvCameraViewFrame inputFrame) {
        Mat mat_rgba = inputFrame.rgba();
        Mat mat_gray = inputFrame.gray();

        MatOfPoint corners = new MatOfPoint();
        Imgproc.goodFeaturesToTrack(mat_gray, corners, 100, 0.01, 10, new Mat(), 3, false, 0.04);
        Point[] cornersArr = corners.toArray();

        for (int i = 0; i < corners.rows(); i++) {
            Imgproc.circle(mat_rgba, cornersArr[i], 10, new Scalar(0, 255, 0), 2);
        }
        return mat_rgba;
    }

    public static Mat RotateMat(Mat mat) {
        Mat rotImage = Imgproc.getRotationMatrix2D(new Point(mat.cols() / 2, mat.rows() / 2), 270, 2.5);
        Imgproc.warpAffine(mat, mat, rotImage, mat.size());
        //Imgproc.warpAffine(mat_gray, mat_gray, rotImage, mat_gray.size());
        return mat;
    }
}
