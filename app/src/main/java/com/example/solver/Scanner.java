package com.example.solver;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

import com.google.android.gms.vision.text.TextBlock;

import org.opencv.android.CameraBridgeViewBase;
import org.opencv.android.Utils;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint;
import org.opencv.core.MatOfPoint2f;
import org.opencv.core.Point;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;

import java.util.ArrayList;
import java.util.List;

public class Scanner {
    public static void GetFinalFrame(Bitmap bitmap) {
        Mat mat_rgba = new Mat(bitmap.getWidth(), bitmap.getHeight(), CvType.CV_8UC1);
        Utils.bitmapToMat(bitmap, mat_rgba);
        //Imgproc.resize(mat_rgba, mat_, new Size(1000, 1000));
        Mat mat_gray = new Mat();
        Imgproc.cvtColor(mat_rgba, mat_gray, Imgproc.COLOR_RGBA2GRAY);

        //Mat horizontalStructure = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, new Size(1,1));
        //Imgproc.erode(mat_gray, mat_gray, horizontalStructure);

        Mat edges = new Mat();
        Imgproc.threshold(mat_gray, edges, 127, 255, Imgproc.THRESH_BINARY);
        //edges,mat_gray  = cv2.threshold(127, 255, Imgproc.THRESH_BINARY);

        Imgproc.Canny(edges, edges, 60, 60 * 3, 3, false);

        //Mat cannyColor = edges.clone();
        //Imgproc.cvtColor(edges, cannyColor, Imgproc.COLOR_GRAY2BGR);
        //Imgproc.threshold(cannyColor, cannyColor, -1, 255, Imgproc.THRESH_BINARY);

/*        Mat lines = new Mat();
        Imgproc.HoughLines(edges, lines, 1, Math.PI / 180, 150);
        for (int i = 0; i < lines.rows(); i++) {
            double[] data = lines.get(i, 0);
            double rho = data[0];
            double theta = data[1];
            double a = Math.cos(theta);
            double b = Math.sin(theta);
            double x0 = a * rho;
            double y0 = b * rho;
            //Drawing lines on the image
            Point pt1 = new Point();
            Point pt2 = new Point();
            pt1.x = Math.round(x0 + 1000 * (-b));
            pt1.y = Math.round(y0 + 1000 * (a));
            pt2.x = Math.round(x0 - 1000 * (-b));
            pt2.y = Math.round(y0 - 1000 * (a));
            Imgproc.line(cannyColor, pt1, pt2, new Scalar(0, 0, 255), 3);
        }*/

        //Imgproc.threshold(mat_gray, mat_gray, 127, 255, Imgproc.THRESH_BINARY);
        //Imgproc.adaptiveThreshold(mat_gray, mat_gray, 200, Imgproc.ADAPTIVE_THRESH_MEAN_C, Imgproc.THRESH_BINARY, 13, 12);

        //Countours
        /*List<MatOfPoint> contours = new ArrayList<>();
        Mat hierarchy = new Mat();
        Imgproc.findContours(mat_gray, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE);
        Imgproc.drawContours(mat_rgba, contours, -1, new Scalar(255, 0, 255), 3);*/

        //Corners
        MatOfPoint corners = new MatOfPoint();
        Imgproc.goodFeaturesToTrack(mat_gray, corners, 200, 0.01, 30, new Mat(), 3, false, 0.04);
        Point[] cornersArr = corners.toArray();
        for (int i = 0; i < corners.rows(); i++) {
            Imgproc.circle(mat_rgba, cornersArr[i], 10, new Scalar(0, 255, 0), 2);
        }
        Utils.matToBitmap(mat_rgba, bitmap);
    }

    public static void GetBetterFrame(Bitmap bitmap, Bitmap ret) {
        Mat mat_rgba = new Mat(bitmap.getWidth(), bitmap.getHeight(), CvType.CV_8UC1);
        Utils.bitmapToMat(bitmap, mat_rgba);
        Mat mat_gray = new Mat(bitmap.getWidth(), bitmap.getHeight(), CvType.CV_8UC1);
        Imgproc.cvtColor(mat_rgba, mat_gray, Imgproc.COLOR_RGBA2GRAY);

        Mat edges = new Mat();
        Imgproc.threshold(mat_gray, edges, 127, 255, Imgproc.THRESH_BINARY);
        Imgproc.Canny(edges, edges, 60, 60 * 3, 3, false);

        List<MatOfPoint> contours = new ArrayList<>();
        Mat hierarchy = new Mat();
        Imgproc.findContours(edges, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE);
        //Imgproc.drawContours(mat_rgba, contours, -1, new Scalar(255, 0, 255), 3);

        /*List<MatOfPoint> temp2 = new ArrayList<>();

        double max_area = 0;
        MatOfPoint biggest = new MatOfPoint();

        for (MatOfPoint contour : contours) {
            //double area = Imgproc.contourArea(contour);
            //if (area > 20) {
                MatOfPoint2f contour2f = new MatOfPoint2f();
                contour.convertTo(contour2f, CvType.CV_32FC2);
                double peri = Imgproc.arcLength(contour2f, true);
                MatOfPoint2f approx = new MatOfPoint2f();
                Imgproc.approxPolyDP(contour2f, approx, 0.02 * peri, true);
                if (approx.size().height == 4) {
                    MatOfPoint temp = new MatOfPoint();
                    approx.convertTo(temp, CvType.CV_32S);
                    temp2.add(temp);
                }
                //if (area > max_area && approx.size().height == 4) {
                //    approx.convertTo(biggest, CvType.CV_32S);
                //    max_area = area;
                //}
            //}
        }*/
        //List<MatOfPoint> contours2 = new ArrayList<>();
        //contours2.add(biggest);
        //Imgproc.drawContours(mat_rgba, temp2, -1, new Scalar(255, 0, 0), 6);

        Utils.matToBitmap(mat_rgba, ret);
    }

    public static void numsFromList(List<TextBlock> textBlockList) {
        /*for (TextBlock textBlock : textBlockList) {

        }*/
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
        return mat;
    }

    public static void clearDetectedNumbers(List<TextBlock> list) {
        List<TextBlock> l = new ArrayList<>();
        for (TextBlock textBlock : list) {
            String str = textBlock.getValue();
            if (!(str.contains("0") || str.contains("1") || str.contains("2") || str.contains("3") || str.contains("4") || str.contains("5") || str.contains("6") || str.contains("7") || str.contains("8") || str.contains("9"))) {
                l.add(textBlock);
            }
        }
        list.removeAll(l);
    }

    public static void drawRectangle(Canvas canvas, android.graphics.Point p1, android.graphics.Point p2) {
        Paint p = new Paint();
        p.setStyle(Paint.Style.FILL_AND_STROKE);
        p.setAntiAlias(true);
        p.setFilterBitmap(true);
        p.setDither(true);
        p.setColor(Color.GREEN);
        p.setStrokeWidth(4);

        canvas.drawLine((float) p1.x, (float) p1.y, (float) p2.x, (float) p1.y, p);//up
        canvas.drawLine((float) p1.x, (float) p1.y, (float) p1.x, (float) p2.y, p);//left
        canvas.drawLine((float) p1.x, (float) p2.y, (float) p2.x, (float) p2.y, p);//down
        canvas.drawLine((float) p2.x, (float) p1.y, (float) p2.x, (float) p2.y, p);
    }

    public static Bitmap convertToGrey(Bitmap src, Bitmap dis) {
        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.setSaturation(0);
        ColorMatrixColorFilter colorMatrixFilter = new ColorMatrixColorFilter(colorMatrix);

        dis = src.copy(Bitmap.Config.ARGB_8888, true);

        Paint paint = new Paint();
        paint.setColorFilter(colorMatrixFilter);

        Canvas canvas = new Canvas(dis);
        canvas.drawBitmap(dis, 0, 0, paint);
        return dis;
    }
}
