package com.example.solver;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.util.Log;
import android.util.SparseArray;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import org.opencv.android.CameraBridgeViewBase;
import org.opencv.android.Utils;
import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfInt;
import org.opencv.core.MatOfPoint;
import org.opencv.core.Point;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.core.TermCriteria;
import org.opencv.imgproc.Imgproc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Scanner {
    public static List<Integer>[] GetFinalFrame(Bitmap bitmap, Bitmap[] bitArr) {
        Bitmap bitmapOut = bitmap;//bitmap.copy(bitmap.getConfig(), true);
        //Bitmap bitmap2 = ApplyScale(bitmap);
        double scale = Math.sqrt(Math.sqrt(Var.height * Var.width) / 5);
        bitmapOut = ApplyScale(bitmap, scale);
        Bitmap bitmapForCensor = bitmapOut.copy(bitmapOut.getConfig(), true);

        int lineLen = (int) Math.sqrt(bitmapOut.getWidth() * bitmapOut.getWidth() + bitmapOut.getHeight() * bitmapOut.getHeight());

        Mat mat_rgba = new Mat(bitmapOut.getWidth(), bitmapOut.getHeight(), CvType.CV_8UC1);
        Utils.bitmapToMat(bitmapOut, mat_rgba);
        Mat mat_gray = new Mat();
        Imgproc.cvtColor(mat_rgba, mat_gray, Imgproc.COLOR_RGBA2GRAY);

        Mat edges = new Mat();
        //Imgproc.threshold(mat_gray, edges, 100, 255, Imgproc.THRESH_BINARY);
        Imgproc.adaptiveThreshold(mat_gray, edges, 255, Imgproc.ADAPTIVE_THRESH_MEAN_C, Imgproc.THRESH_BINARY, 25, 27);

        //
        Utils.matToBitmap(edges, bitmapForCensor);
        List<Text.Element> elementList = Scanner.ScanImage(bitmapForCensor);
        for (Text.Element element : elementList) {
            int x = element.getCornerPoints()[0].x;
            int y = element.getCornerPoints()[0].y;
            int height = (element.getCornerPoints()[2].x - element.getCornerPoints()[0].x);
            int width = (element.getCornerPoints()[2].y - element.getCornerPoints()[0].y);
            Imgproc.rectangle(edges, new Rect(x, y, height, width), new Scalar(255, 255, 255), Imgproc.FILLED);
            //Scanner.drawBorderRectangle(canvasGreen, element.getCornerPoints()[0], element.getCornerPoints()[2]);
        }

        Imgproc.Canny(edges, edges, 60, 60 * 3, 3, false);

        Mat clearColor = mat_gray.clone();
        Imgproc.threshold(clearColor, clearColor, -1, 255, Imgproc.THRESH_BINARY);
        Mat lines = new Mat();
        Imgproc.HoughLines(edges, lines, 1, Math.PI / 180, 150, 500, 10);

/*        lines = np.reshape(lines, (-1, 2));

        List horizontal_lines_rho = new ArrayList();
        List horizontal_lines_theta = new ArrayList();
        List vertical_lines_rho = new ArrayList();
        List vertical_lines_theta = new ArrayList();

        //for rho, theta in lines:
        for (int i = 0; i < lines.; i++) {
            if (theta < 20 * Math.PI / 180 || theta > 160 * Math.PI / 180) {
                horizontal_lines_rho.add(rho);
            .add(theta);
            } else if (70 * Math.PI / 180 < theta && theta < 110 * Math.PI / 180) {
                vertical_lines_rho.add(rho);
                vertical_lines_theta.add(theta);
            }
        }

        //if not len (horizontal_lines) or not len (vertical_lines):  return []

        List intersection_points = new ArrayList();
        for (Object r_hor : horizontal_lines_rho) {
            for (Object th_hor : horizontal_lines_theta) {
                for (Object r_ver : vertical_lines_rho) {
                    for (Object th_ver : vertical_lines_theta) {
                        a = np.array([[np.cos(th_hor), np.sin(th_hor)], [np.cos(th_ver), np.sin(th_ver)]]);
                        b = np.array([r_hor, r_ver]);
                        intersection_point = np.linalg.solve(a, b);
                        intersection_points.append(intersection_point);
        }}}}*/

        List<double[]> listVertical = new ArrayList<>();
        List<double[]> listHorizontal = new ArrayList<>();
        int maxAngle = 2;
        for (int i = 0; i < lines.rows(); i++) {
            double[] data = lines.get(i, 0);
            double rho = data[0];
            double theta = data[1];
            if ((theta < maxAngle * Math.PI / 180 || theta > (180 - maxAngle) * Math.PI / 180) || ((90 - maxAngle) * Math.PI / 180 < theta && theta < (90 + maxAngle) * Math.PI / 180)) {
                double a = Math.cos(theta);
                double b = Math.sin(theta);
                double x0 = a * rho;
                double y0 = b * rho;
                //Drawing lines on the image
                Point pt1 = new Point();
                Point pt2 = new Point();
                pt1.x = Math.round(x0 + lineLen * (-b));
                pt1.y = Math.round(y0 + lineLen * (a));
                pt2.x = Math.round(x0 - lineLen * (-b));
                pt2.y = Math.round(y0 - lineLen * (a));
                if ((theta < maxAngle * Math.PI / 180 || theta > (180 - maxAngle) * Math.PI / 180)) {
                    Imgproc.line(clearColor, pt1, pt2, new Scalar(10, 10, 10), 2);
                    listVertical.add(data);
                } else {
                    Imgproc.line(clearColor, pt1, pt2, new Scalar(0, 0, 0), 2);
                    listHorizontal.add(data);
                }
            }
        }

        List<Point> points = new ArrayList<>();
        List<Integer> pointsX = new ArrayList<>();
        List<Integer> pointsY = new ArrayList<>();

        for (double[] lineV : listVertical) {
            for (double[] lineH : listHorizontal) {
                Point point = intersection(lineV, lineH);
                //Imgproc.circle(clearColor, point, 4, new Scalar(150, 150, 150), 3);
                points.add(point);
                pointsX.add((int) point.x);
                pointsY.add((int) point.y);
            }
        }

        //TermCriteria criteria = new TermCriteria(TermCriteria.COUNT, 100, 1);
        TermCriteria criteria = new TermCriteria(TermCriteria.EPS + TermCriteria.MAX_ITER, 100, 1);
        //X
        Mat tempMatX = new Mat(pointsX.size(), 1, CvType.CV_32S);
        Mat centersX = new Mat();
        Mat labelsX = new Mat();
        int[] pointsArrayX = new int[pointsX.size()];
        for (int i = 0; i < pointsX.size(); i++) {
            pointsArrayX[i] = pointsX.get(i);
        }
        tempMatX.put(0, 0, pointsArrayX);
        tempMatX.convertTo(tempMatX, CvType.CV_32F);
        Core.kmeans(tempMatX, Var.width + 1, labelsX, criteria, 1, Core.KMEANS_PP_CENTERS, centersX);
        //Y
        Mat labelsY = new Mat();
        Mat centersY = new Mat();
        Mat tempMatY = new Mat(pointsY.size(), 1, CvType.CV_32S);
        int[] pointsArrayY = new int[pointsY.size()];
        for (int i = 0; i < pointsY.size(); i++) {
            pointsArrayY[i] = pointsY.get(i);
        }
        tempMatY.put(0, 0, pointsArrayY);
        tempMatY.convertTo(tempMatY, CvType.CV_32F);
        Core.kmeans(tempMatY, Var.height + 1, labelsY, criteria, 1, Core.KMEANS_PP_CENTERS, centersY);
        //
        /*for (int i = 0; i < centersY.size().height; i++) {
            for (int j = 0; j < centersX.size().height; j++) {
                Point point = new Point(centersX.get(i, 0)[0], centersY.get(j, 0)[0]);
                Imgproc.circle(clearColor, point, 10, new Scalar(150, 150, 150), 3);
            }
        }*/
        List<Integer>[] cordArray = new ArrayList[2];

        List<Integer> xCordUpgraded = new ArrayList<>();
        for (int c = 0; c < centersX.size().height; c++) {
            //Point point = new Point(centersX.get(i, 0)[0], centersY.get(j, 0)[0]);
            xCordUpgraded.add((int) centersX.get(c, 0)[0]);
        }
        Collections.sort(xCordUpgraded);

        List<Integer> yCordUpgraded = new ArrayList<>();
        for (int c = 0; c < centersY.size().height; c++) {
            //Point point = new Point(centersX.get(i, 0)[0], centersY.get(j, 0)[0]);
            yCordUpgraded.add((int) centersY.get(c, 0)[0]);
        }
        Collections.sort(yCordUpgraded);


        UpScale(bitmap, bitmapOut, xCordUpgraded, yCordUpgraded);
        cordArray[0] = xCordUpgraded;
        cordArray[1] = yCordUpgraded;

        bitArr[0] = bitmapOut;

        return cordArray;
    }

    public static Bitmap getAdaptiveThreshold(Bitmap bitmap) {
        Bitmap bitmapOut = bitmap.copy(bitmap.getConfig(), true);
        //Bitmap bitmap2 = ApplyScale(bitmap);

        int lineLen = (int) Math.sqrt(bitmapOut.getWidth() * bitmapOut.getWidth() + bitmapOut.getHeight() * bitmapOut.getHeight());

        Mat mat_rgba = new Mat(bitmapOut.getWidth(), bitmapOut.getHeight(), CvType.CV_8UC1);
        Utils.bitmapToMat(bitmapOut, mat_rgba);
        Mat mat_gray = new Mat();
        Imgproc.cvtColor(mat_rgba, mat_gray, Imgproc.COLOR_RGBA2GRAY);

        Mat edges = new Mat();
        Imgproc.adaptiveThreshold(mat_gray, edges, 255, Imgproc.ADAPTIVE_THRESH_MEAN_C, Imgproc.THRESH_BINARY, 25, 27);

        Utils.matToBitmap(edges, bitmap);
        return bitmapOut;
    }

    public static List<Integer> getBest(List<Integer> list, int count) {
        Collections.sort(list);
        List<Integer> newList = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            int mean = 0;
            for (int c = 0; c < count; c++) {
                mean += list.get(i * count + c);
            }
            mean /= count;
            newList.add(mean);
        }
        return newList;
    }

    public static List<List<Integer>>[] getNums(Bitmap bitmap, List<Integer>[] cords, Context sth) {
        List<List<Integer>>[] numArray = new ArrayList[2];
        numArray[0] = new ArrayList<>();
        numArray[1] = new ArrayList<>();

        //TextRecognizer textRecognizer = new TextRecognizer.Builder(sth).build();

        for (int i = 0; i < cords[0].size() - 1; i++) {
            Bitmap localBitmap = Bitmap.createBitmap(bitmap, cords[0].get(i), 0, cords[0].get(i + 1) - cords[0].get(i), cords[1].get(0));

            //Frame frame = new Frame.Builder().setBitmap(localBitmap).build();
            //SparseArray<TextBlock> textBlockSpareArray = textRecognizer.detect(frame);
            //List<Element> tbList = toElementList(SparseArrayToList(textBlockSpareArray));
            List<Text.Element> symbolList = ScanImage(localBitmap);

            List<Integer> localList = new ArrayList<>();
            addNum(localList, symbolList);
            numArray[0].add(localList);
        }

        for (int i = 0; i < cords[1].size() - 1; i++) {
            Bitmap localBitmap = Bitmap.createBitmap(bitmap, 0, cords[1].get(i), cords[0].get(0), cords[1].get(i + 1) - cords[1].get(i));

            //Frame frame = new Frame.Builder().setBitmap(localBitmap).build();
            //SparseArray<TextBlock> textBlockSpareArray = textRecognizer.detect(frame);
            //List<Element> tbList = toElementList(SparseArrayToList(textBlockSpareArray));
            List<Text.Element> symbolList = ScanImage(localBitmap);

            List<Integer> localList = new ArrayList<>();
            addNum(localList, symbolList);
            numArray[1].add(localList);
        }
        return numArray;
    }

    public static void drawLine(Canvas canvas, int x1, int y1, int x2, int y2) {
        Paint p = new Paint();
        p.setStyle(Paint.Style.FILL_AND_STROKE);
        p.setAntiAlias(true);
        p.setFilterBitmap(true);
        p.setDither(true);
        p.setColor(Color.RED);
        p.setStrokeWidth(4);

        canvas.drawLine(x1, y1, x2, y2, p);
    }

    public static void getNumBitmap(Bitmap bitmap, List<Integer>[] cords, List<Bitmap> bitList) {
        //List<Bitmap> bitList = new ArrayList<Bitmap>();
        //TextRecognizer textRecognizer = new TextRecognizer.Builder(sth).build();
        Bitmap bitmap2 = bitmap.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(bitmap2);

        for (int i = 0; i < cords[0].size() - 1; i++) {
            Bitmap localBitmap = Bitmap.createBitmap(bitmap, cords[0].get(i), 0, cords[0].get(i + 1) - cords[0].get(i), cords[1].get(1));
            bitList.add(localBitmap);

            drawLine(canvas, cords[0].get(i), 0, cords[0].get(i), cords[1].get(1));
            drawLine(canvas, cords[0].get(i + 1), 0, cords[0].get(i + 1), cords[1].get(1));


            //Frame frame = new Frame.Builder().setBitmap(localBitmap).build();
            //SparseArray<TextBlock> textBlockSpareArray = textRecognizer.detect(frame);
            //List tbList = SparseArrayToList(textBlockSpareArray);
            List<Text.Element> symbolList = ScanImage(localBitmap);

            List<Integer> localList = new ArrayList<>();
            addNum(localList, symbolList);
            //numArray[0].add(localList);
        }

        for (int i = 0; i < cords[1].size() - 1; i++) {
            Bitmap localBitmap = Bitmap.createBitmap(bitmap, 0, cords[1].get(i), cords[0].get(1), cords[1].get(i + 1) - cords[1].get(i));
            bitList.add(localBitmap);

            drawLine(canvas, 0, cords[1].get(i), cords[0].get(1), cords[1].get(i));
            drawLine(canvas, 0, cords[1].get(i + 1), cords[0].get(1), cords[1].get(i + 1));

            //Frame frame = new Frame.Builder().setBitmap(localBitmap).build();
            //SparseArray<TextBlock> textBlockSpareArray = textRecognizer.detect(frame);
            //List tbList = SparseArrayToList(textBlockSpareArray);
            List<Text.Element> symbolList = ScanImage(localBitmap);

            List<Integer> localList = new ArrayList<>();
            addNum(localList, symbolList);
            //numArray[1].add(localList);
        }

        bitList.add(bitmap2);
        //return bitList;
    }

    public static void getNumBitmap2(Bitmap bitmap, List<Integer>[] cords, List<Bitmap> bitList, Context sth) {
        //List<Bitmap> bitList = new ArrayList<Bitmap>();
        //TextRecognizer textRecognizer = new TextRecognizer.Builder(sth).build();
        //Bitmap bitmap2 = bitmap.copy(Bitmap.Config.ARGB_8888, true);
        //Canvas canvas = new Canvas(bitmap2);

        for (int i = 0; i < cords[0].size() - 1; i++) {
            Bitmap localBitmap = Bitmap.createBitmap(bitmap, cords[0].get(i), 0, cords[0].get(i + 1) - cords[0].get(i), cords[1].get(1));
            Canvas canvas = new Canvas(localBitmap);

            //Frame frame = new Frame.Builder().setBitmap(localBitmap).build();
            //SparseArray<TextBlock> textBlockSpareArray = textRecognizer.detect(frame);
            //List<TextBlock> tbList = SparseArrayToList(textBlockSpareArray);
            List<Text.Element> symbolList = ScanImage(localBitmap);

            for (Text.Element block : symbolList) {
                Scanner.drawBorderRectangle(canvas, block.getCornerPoints()[0], block.getCornerPoints()[2]);
            }
            bitList.add(localBitmap);
        }

        for (int i = 0; i < cords[1].size() - 1; i++) {
            Bitmap localBitmap = Bitmap.createBitmap(bitmap, 0, cords[1].get(i), cords[0].get(1), cords[1].get(i + 1) - cords[1].get(i));
            Canvas canvas = new Canvas(localBitmap);

            //Frame frame = new Frame.Builder().setBitmap(localBitmap).build();
            //SparseArray<TextBlock> textBlockSpareArray = textRecognizer.detect(frame);
            //List<TextBlock> tbList = SparseArrayToList(textBlockSpareArray);
            List<Text.Element> symbolList = ScanImage(localBitmap);

            for (Text.Element block : symbolList) {
                Scanner.drawBorderRectangle(canvas, block.getCornerPoints()[0], block.getCornerPoints()[2]);
            }
            bitList.add(localBitmap);
        }
    }

    public static void addNum(List<Integer> listOut, List<Text.Element> listText) {
        clearDetectedNumbers(listText);
        for (Text.Element ele : listText) {
            String str = ele.getText();
            str = str.replace("\n", " ");
            str = str.replace("|", " ");

            String[] strings = str.split(" ");
            for (String numString : strings) {
                try {
                    int num = Integer.parseInt(numString);
                    listOut.add(num);
                    //temp += numString + "\n";
                    Log.d("SW_C3PO", numString);
                } catch (Exception ignored) {
                    if (Objects.equals(numString, "o") || Objects.equals(numString, "O")) {
                        listOut.add(0);
                        Log.d("SW_C3PO", "False 0: " + numString);
                    } else {
                        Log.d("SW_C3PO-2", "False: " + numString);
                    }
                }
            }
        }
    }

    public static List<Text.TextBlock> SparseArrayToList(SparseArray sparseArray) {
        List<Text.TextBlock> list = new ArrayList<Text.TextBlock>();
        for (int tb = 0; tb < sparseArray.size(); tb++) {
            list.add((Text.TextBlock) sparseArray.valueAt(tb));
        }
        return list;
    }

    /*public static List<Text.Element> toElementList(List<Text.TextBlock> textBlockList) {
        List<Element> list = new ArrayList<Element>();
        for (Text.TextBlock textBlock : textBlockList) {
            for (Object lineO : textBlock.getComponents()){
                Line line = (Line) lineO;
                for (Object elementO : line.getComponents()) {
                    Element element = (Element) elementO;
                    list.add(element);
                }
            }
        }
        return list;
    }*/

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

    public static void clearDetectedNumbers(List<Text.Element> list) {
        List<Text.Element> l = new ArrayList<>();
        for (Text.Element element : list) {
            String str = element.getText();
            if (!(str.contains("0") || str.contains("1") || str.contains("2") || str.contains("3") || str.contains("4") || str.contains("5") || str.contains("6") || str.contains("7") || str.contains("8") || str.contains("9"))) {
                if (!(str.contains("o") || str.contains("O"))) {
                    l.add(element);
                }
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
        p.setColor(Color.WHITE);
        p.setStrokeWidth(4);

        //Log.d("K-2SO",  p1.x + " " + p1.y + " " + p2.x + " " + p2.y);
        canvas.drawRect((float) p1.x, (float) p1.y, (float) p2.x, (float) p2.y, p);


    /*    canvas.drawLine((float) p1.x, (float) p1.y, (float) p2.x, (float) p1.y, p);//up
        canvas.drawLine((float) p1.x, (float) p1.y, (float) p1.x, (float) p2.y, p);//left
        canvas.drawLine((float) p1.x, (float) p2.y, (float) p2.x, (float) p2.y, p);//down
        canvas.drawLine((float) p2.x, (float) p1.y, (float) p2.x, (float) p2.y, p);*/
    }

    public static void drawRectangle2(Canvas canvas, android.graphics.Point p1, android.graphics.Point p2, int x, int y) {
        Paint p = new Paint();
        p.setStyle(Paint.Style.FILL_AND_STROKE);
        p.setAntiAlias(true);
        p.setFilterBitmap(true);
        p.setDither(true);
        p.setColor(Color.WHITE);
        p.setStrokeWidth(4);

        int left = Math.min(p1.x + x, canvas.getWidth());
        int right = Math.min(p2.x + x, canvas.getWidth());
        int top = Math.min(p1.y + y, canvas.getHeight());
        int bottom = Math.min(p2.y + y, canvas.getHeight());
        canvas.drawRect(left, top, right, bottom, p);
    }

    public static void drawBorderRectangle(Canvas canvas, android.graphics.Point p1, android.graphics.Point p2) {
        Paint p = new Paint();
        p.setStyle(Paint.Style.STROKE);
        p.setAntiAlias(true);
        p.setFilterBitmap(true);
        p.setDither(true);
        p.setColor(Color.GREEN);
        p.setStrokeWidth(4);

        //Log.d("K-2SO",  p1.x + " " + p1.y + " " + p2.x + " " + p2.y);
        canvas.drawRect((float) p1.x, (float) p1.y, (float) p2.x, (float) p2.y, p);


    /*    canvas.drawLine((float) p1.x, (float) p1.y, (float) p2.x, (float) p1.y, p);//up
        canvas.drawLine((float) p1.x, (float) p1.y, (float) p1.x, (float) p2.y, p);//left
        canvas.drawLine((float) p1.x, (float) p2.y, (float) p2.x, (float) p2.y, p);//down
        canvas.drawLine((float) p2.x, (float) p1.y, (float) p2.x, (float) p2.y, p);*/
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

    public static Bitmap ApplyScale(Bitmap bitmap, double scale) {
        int dstWidth = bitmap.getWidth();
        int dstHeight = bitmap.getHeight();
        if (dstWidth > dstHeight) {
            dstHeight = (int) (1000 * dstHeight * scale / dstWidth);
            dstWidth = (int) (1000 * scale);
        } else {
            dstWidth = (int) (1000 * dstWidth * scale / dstHeight);
            dstHeight = (int) (1000 * scale);
        }
        return Bitmap.createScaledBitmap(bitmap, dstWidth, dstHeight, false);
    }

    public static void UpScale(Bitmap bitmap, Bitmap bitNow, List<Integer> xCordUpgraded, List<Integer> yCordUpgraded) {
        int dstWidth = bitmap.getWidth();
        int dstHeight = bitmap.getHeight();
        for (int i = 0; i < xCordUpgraded.size(); i++) {
            xCordUpgraded.set(i, xCordUpgraded.get(i) * dstWidth / bitNow.getWidth());
        }
        for (int i = 0; i < yCordUpgraded.size(); i++) {
            yCordUpgraded.set(i, yCordUpgraded.get(i) * dstHeight / bitNow.getHeight());
        }
        //int[] arr = new int[]{x, y};
        //return arr;
    }

    //TEST for printing steps of image recognition
    public static void TEST(Bitmap bitmap, List<Bitmap> bitmapList) {
        Bitmap bitmapOut = bitmap;//bitmap.copy(bitmap.getConfig(), true);

        double scale = Math.sqrt(Math.sqrt(Var.height * Var.width) / 5);
        bitmapOut = ApplyScale(bitmap, scale);
        Bitmap bitmap2 = ApplyScale(bitmap, scale);
        Bitmap bitmapForCensor = bitmap2.copy(bitmap2.getConfig(), true);

        int lineLen = (int) Math.sqrt(bitmapOut.getWidth() * bitmapOut.getWidth() + bitmapOut.getHeight() * bitmapOut.getHeight());

        Mat mat_rgba = new Mat(bitmapOut.getWidth(), bitmapOut.getHeight(), CvType.CV_8UC1);
        Utils.bitmapToMat(bitmapOut, mat_rgba);
        Mat mat_gray = new Mat();
        Imgproc.cvtColor(mat_rgba, mat_gray, Imgproc.COLOR_RGBA2GRAY);

        Utils.matToBitmap(mat_gray, bitmap2);
        bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));

        Mat edges = new Mat();
        //Imgproc.threshold(mat_gray, edges, 100, 255, Imgproc.THRESH_BINARY);

        //
        Imgproc.threshold(mat_gray, edges, 0, 255, Imgproc.THRESH_BINARY + Imgproc.THRESH_OTSU);
        Utils.matToBitmap(edges, bitmap2);
        bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));
        //Gauss Adaptive
        /*Imgproc.adaptiveThreshold(mat_gray, edges, 255, Imgproc.ADAPTIVE_THRESH_GAUSSIAN_C, Imgproc.THRESH_BINARY, 25, 27);
        Utils.matToBitmap(edges, bitmap2);
        bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));*/

        //Adaptive
        Imgproc.adaptiveThreshold(mat_gray, edges, 255, Imgproc.ADAPTIVE_THRESH_MEAN_C, Imgproc.THRESH_BINARY, 25, 27);
        Utils.matToBitmap(edges, bitmap2);
        bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));


        //Censor 1
        Utils.matToBitmap(edges, bitmapForCensor);
        List<Text.Element> elementList = Scanner.ScanImage(bitmapForCensor);
        clearDetectedNumbers(elementList);
        for (Text.Element element : elementList) {
            int x = element.getCornerPoints()[0].x;
            int y = element.getCornerPoints()[0].y;
            int height = (element.getCornerPoints()[2].x - element.getCornerPoints()[0].x);
            int width = (element.getCornerPoints()[2].y - element.getCornerPoints()[0].y);
            Imgproc.rectangle(edges, new Rect(x, y, height, width), new Scalar(255, 255, 255), Imgproc.FILLED);
            //Scanner.drawBorderRectangle(canvasGreen, element.getCornerPoints()[0], element.getCornerPoints()[2]);
        }
        Utils.matToBitmap(edges, bitmap2);
        bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));
        //Censor 2
        Utils.matToBitmap(edges, bitmapForCensor);
        elementList = Scanner.ScanImage(bitmapForCensor);
        clearDetectedNumbers(elementList);
        for (Text.Element element : elementList) {
            int x = element.getCornerPoints()[0].x;
            int y = element.getCornerPoints()[0].y;
            int height = (element.getCornerPoints()[2].x - element.getCornerPoints()[0].x);
            int width = (element.getCornerPoints()[2].y - element.getCornerPoints()[0].y);
            Imgproc.rectangle(edges, new Rect(x, y, height, width), new Scalar(255, 255, 255), Imgproc.FILLED);
            //Scanner.drawBorderRectangle(canvasGreen, element.getCornerPoints()[0], element.getCornerPoints()[2]);
        }
        Utils.matToBitmap(edges, bitmap2);
        bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));


        Utils.matToBitmap(edges, bitmap2);
        bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));


        Imgproc.Canny(edges, edges, 60, 60 * 3, 3, false);

        Utils.matToBitmap(edges, bitmap2);
        bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));

        /*for (Element element : elementList) {
            int x = element.getCornerPoints()[0].x * bitmap2.getWidth() / bitmap.getWidth();
            int y = element.getCornerPoints()[0].y * bitmap2.getHeight() / bitmap.getHeight();
            int height = (element.getCornerPoints()[2].x - element.getCornerPoints()[0].x) * bitmap2.getWidth() / bitmap.getWidth();
            int width = (element.getCornerPoints()[2].y - element.getCornerPoints()[0].y) * bitmap2.getHeight() / bitmap.getHeight();
            Imgproc.rectangle(clearColor, new Rect(x, y, height, width), new Scalar( 125, 125, 255 ));
            //Scanner.drawBorderRectangle(canvasGreen, element.getCornerPoints()[0], element.getCornerPoints()[2]);
        }*/
        //Utils.matToBitmap(clearColor, bitmap2);
        //bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));

        Mat lines = new Mat();
        Imgproc.HoughLines(edges, lines, 1, Math.PI / 180, 140, 500, 10);

        Mat clearColor = mat_gray.clone();
        Imgproc.threshold(clearColor, clearColor, -1, 255, Imgproc.THRESH_BINARY);
        Mat clearPointsColor = clearColor.clone();

        List<double[]> listVertical = new ArrayList<>();
        List<double[]> listHorizontal = new ArrayList<>();

        int maxAngle = 5;
        for (int i = 0; i < lines.rows(); i++) {
            double[] data = lines.get(i, 0);
            double rho = data[0];
            double theta = data[1];
            if ((theta < maxAngle * Math.PI / 180 || theta > (180 - maxAngle) * Math.PI / 180) || ((90 - maxAngle) * Math.PI / 180 < theta && theta < (90 + maxAngle) * Math.PI / 180)) {
                //if (theta == 90 * Math.PI / 180) {
                double a = Math.cos(theta);
                double b = Math.sin(theta);
                double x0 = a * rho;
                double y0 = b * rho;

                //Drawing lines on the image
                Point pt1 = new Point();
                Point pt2 = new Point();
                pt1.x = Math.round(x0 + lineLen * (-b));
                pt1.y = Math.round(y0 + lineLen * (a));
                pt2.x = Math.round(x0 - lineLen * (-b));
                pt2.y = Math.round(y0 - lineLen * (a));
                if ((theta < maxAngle * Math.PI / 180 || theta > (180 - maxAngle) * Math.PI / 180)) {
                    Imgproc.line(clearColor, pt1, pt2, new Scalar(10, 10, 10), 2);
                    listVertical.add(data);
                } else {
                    Imgproc.line(clearColor, pt1, pt2, new Scalar(0, 0, 0), 2);
                    listHorizontal.add(data);
                }
            }
        }
        Utils.matToBitmap(clearColor, bitmap2);
        bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));

        List<Point> points = new ArrayList<>();
        List<Integer> pointsX = new ArrayList<>();
        List<Integer> pointsY = new ArrayList<>();

        for (double[] lineV : listVertical) {
            for (double[] lineH : listHorizontal) {
                Point point = intersection(lineV, lineH);
                //Imgproc.circle(clearColor, point, 4, new Scalar(150, 150, 150), 3);
                points.add(point);
                pointsX.add((int) point.x);
                pointsY.add((int) point.y);
            }
        }



        //TermCriteria criteria = new TermCriteria(TermCriteria.COUNT, 100, 1);
        TermCriteria criteria = new TermCriteria(TermCriteria.EPS + TermCriteria.MAX_ITER, 100, 1);
        //X
        Mat tempMatX = new Mat(pointsX.size(), 1, CvType.CV_32S);
        Mat centersX = new Mat();
        Mat labelsX = new Mat();
        int[] pointsArrayX = new int[pointsX.size()];
        for (int i = 0; i < pointsX.size(); i++) {
            pointsArrayX[i] = pointsX.get(i);
        }
        tempMatX.put(0, 0, pointsArrayX);
        tempMatX.convertTo(tempMatX, CvType.CV_32F);
        Core.kmeans(tempMatX, Var.width + 1, labelsX, criteria, 1, Core.KMEANS_PP_CENTERS, centersX);
        //Y
        Mat labelsY = new Mat();
        Mat centersY = new Mat();
        Mat tempMatY = new Mat(pointsY.size(), 1, CvType.CV_32S);
        int[] pointsArrayY = new int[pointsY.size()];
        for (int i = 0; i < pointsY.size(); i++) {
            pointsArrayY[i] = pointsY.get(i);
        }
        tempMatY.put(0, 0, pointsArrayY);
        tempMatY.convertTo(tempMatY, CvType.CV_32F);
        Core.kmeans(tempMatY, Var.height + 1, labelsY, criteria, 1, Core.KMEANS_PP_CENTERS, centersY);
        //
        for (int i = 0; i < centersY.size().height; i++) {
            for (int j = 0; j < centersX.size().height; j++) {
                Point point = new Point(centersX.get(i, 0)[0], centersY.get(j, 0)[0]);
                Imgproc.circle(clearColor, point, 10, new Scalar(150, 150, 150), 3);
            }
        }

        //criteria = (cv.TERM_CRITERIA_EPS + cv.TERM_CRITERIA_MAX_ITER, 10, 1.0)
        //ret,label,center=cv.kmeans(Z,2,None,criteria,10,cv.KMEANS_RANDOM_CENTERS)
        //Core.kmeans(, (Var.width+1)*(Var.height+1), );

        Utils.matToBitmap(clearColor, bitmap2);
        bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));

        //TermCriteria criteria = new TermCriteria(TERM_CRITERIA_EPS + TERM_CRITERIA_MAX_ITER, 10, 1.0);
        //Core.kmeans(,(Var.width) * (Var.height), 10, Core.KMEANS_RANDOM_CENTERS);
        //Imgproc.kmeans


        //Mat kernel = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, new Size((3 * 3) + 1, (3 * 3) + 1));
        //Imgproc.erode(clearColor, clearColor, kernel);
        //Imgproc.erode(clearColor, clearColor, kernel);
        //Utils.matToBitmap(clearColor, bitmap2);
        //bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));

        //Imgproc.dilate(clearColor, clearColor, kernel);
        //Imgproc.dilate(clearColor, clearColor, kernel);
        //Utils.matToBitmap(clearColor, bitmap2);
        //bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));

        //Corners
        ///MatOfPoint corners = new MatOfPoint();
        ///Imgproc.goodFeaturesToTrack(clearColor, corners, 500, 0.50, 50 * scale, new Mat(), 3, false, 0.04);
        ///Point[] cornersArr = corners.toArray();
        ///for (int i = 0; i < corners.rows(); i++) {
        ///    Imgproc.circle(mat_gray, cornersArr[i], 10, new Scalar(150, 150, 150), 4);
        ///}
        for (int i = 0; i < centersY.size().height; i++) {
            for (int j = 0; j < centersX.size().height; j++) {
                Point point = new Point(centersX.get(i, 0)[0], centersY.get(j, 0)[0]);
                Imgproc.circle(mat_gray, point, 10, new Scalar(150, 150, 150), 3);
            }
        }

        Utils.matToBitmap(mat_gray, bitmap2);
        bitmapList.add(bitmap2.copy(bitmap2.getConfig(), true));
    }

    public static List<Text.Element> ScanImage(Bitmap bitmap) {
        List<Text.Element> elementList = new ArrayList<>();

        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        Task<Text> result = recognizer.process(image)
                .addOnSuccessListener(new OnSuccessListener<Text>() {
                    @Override
                    public void onSuccess(Text visionText) {

                    }
                })
                .addOnFailureListener(
                        new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {

                            }
                        });

        for (int i = 0; i < 1000; i++) {
            try {
                Thread.sleep(10);
                if (result.isComplete()) break;
            } catch (Exception e) {

            }
        }
        //Log.d("Fotowoltaika", "Scan worked!");

        //String resultText = result.getText();
        for (Text.TextBlock block : result.getResult().getTextBlocks()) {
            //String blockText = block.getText();
            //Point[] blockCornerPoints = block.getCornerPoints();
            //Rect blockFrame = block.getBoundingBox();
            for (Text.Line line : block.getLines()) {
                //String lineText = line.getText();
                //Point[] lineCornerPoints = line.getCornerPoints();
                //Rect lineFrame = line.getBoundingBox();
                for (Text.Element element : line.getElements()) {
                    //String elementText = element.getText();
                    //Point[] elementCornerPoints = element.getCornerPoints();
                    //Rect elementFrame = element.getBoundingBox();
                    elementList.add(element);
                    /*Log.d("R2D2", "Symbols : " + element.getSymbols());
                    for (Text.Symbol symbol : element.getSymbols()) {
                        //String symbolText = Element.getText();
                        //Point[] symbolCornerPoints = Element.getCornerPoints();
                        //android.graphics.Rect symbolFrame = Element.getBoundingBox();

                    }*/
                }
            }
        }
        return elementList;
    }

    public static Point intersection(double[] line1, double[] line2) {
        double rho1 = line1[0];
        double theta1 = line1[1];
        double rho2 = line2[0];
        double theta2 = line2[1];
        //double[] A = new double[] {Math.cos(theta1), Math.sin(theta1), Math.cos(theta2), Math.sin(theta2)};
        //double[] b = new double[] {rho1, rho2};

        double x0 = Math.cos(theta1) * rho1 + Math.cos(theta2) * rho2;
        double y0 = Math.sin(theta1) * rho1 + Math.sin(theta2) * rho2;
        return new Point(Math.round(x0), Math.round(y0));
    }
}
