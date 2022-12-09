package com.example.solver;

import android.graphics.Color;
import android.util.Log;

//import com.google.android.gms.vision.text.TextBlock;

import com.google.mlkit.vision.text.Text;

import java.util.ArrayList;
import java.util.List;

import solver.NonogramBoard;
import solver.Solver;

public class Var {
    public static Integer Width() {
        return nonogramBoard.Width();
    }

    public static Integer Height() {
        return nonogramBoard.Height();
    }

    public static final String version = "22C12";
    public static final String author = "Szymon Startek";

    public static int width;
    public static int height;

    public static List<Integer>[] hor;
    public static List<Integer>[] ver;
    public static NonogramBoard nonogramBoard;

    public static boolean colorBlind = true;

    static void removeZerosInNums() {
        List<Integer> zeroList = new ArrayList<>();
        zeroList.add(0);
        for (List<Integer> integers : hor) {
            if (integers.size() > 1) {
                integers.removeAll(zeroList);
            }
            if (integers.size() == 0) {
                integers.add(0);
            }
        }
        for (List<Integer> integers : ver) {
            if (integers.size() > 1) {
                integers.removeAll(zeroList);
            }
            if (integers.size() == 0) {
                integers.add(0);
            }
        }
    }

    static void blankNonogram() {
        hor = new List[height];
        ver = new List[width];

        for (int i = 0; i < height; i++) {
            hor[i] = new ArrayList<>();
            hor[i].add(0);
        }
        for (int i = 0; i < width; i++) {
            ver[i] = new ArrayList<>();
            ver[i].add(0);
        }
        nonogramBoard = new NonogramBoard(hor, ver);
    }

    public static boolean betterNonogram() {
        Log.d("BB-8", "ON AIR");
        //Horizontal
        boolean change = false;
        for (int i = 0; i < hor.length; i++) {
            int sum = sum(hor[i]);
            int count = hor[i].size();
            for (int n = 0; n < count; n++) {
                int num = hor[i].get(n);
                if (sum + count > width && num > 10) {
                    int numNext = num % 10;
                    int numNew = (num - numNext) / 10;
                    hor[i].set(n, numNew);
                    hor[i].add(n + 1, numNext);
                    change = true;
                    Log.d("BB-8", "Horizontal new: " + numNew + " next: " + numNext);
                    if (num >= 100) i--;
                }
            }
        }
        //Vertical
        for (int i = 0; i < ver.length; i++) {
            int sum = sum(ver[i]);
            int count = ver[i].size();
            for (int n = 0; n < count; n++) {
                int num = ver[i].get(n);
                if (sum + count > height && num > 10) {
                    int numNext = num % 10;
                    int numNew = (num - numNext) / 10;
                    ver[i].set(n, numNew);
                    if (numNext != 1) ver[i].add(n + 1, numNext);
                    change = true;
                    Log.d("BB-8", "Vertical new: " + numNew + " next: " + numNext);
                    if (num >= 100) i--;
                }
            }
        }
        return change;
    }

    private static int sum(List<Integer> list) {
        int total = 0;
        for (int n : list) {
            total += n;
        }
        return total;
    }

    static String getInfoMessage(Solver solver) {
        if (solver.isSolved()) {
            if (solver.stepsSCP.isEmpty()) {
                return "This nonogram has exactly 1 solution";
            } else {
                return "This nonogram may have more than 1 solution";
            }
        } else {
            return "This nonogram has no solution";
        }
    }

    static String getErrorMessage(int error) {
        if (error > 0) {
            if (error == 1) {
                return "A sum of the upper numbers is different than a sum of numbers on the left";
            } else if (error == 2) {
                return "There is line that is impossible to mark with this size of nonogram";
            }
        }
        return "";
    }

    public static void blankerNonogram() {
        hor = new List[height];
        ver = new List[width];

        for (int i = 0; i < height; i++) {
            hor[i] = new ArrayList<>();
        }
        for (int i = 0; i < width; i++) {
            ver[i] = new ArrayList<>();
        }
        nonogramBoard = new NonogramBoard(hor, ver);
    }
}

//Droids
//Gonk - Start message
//C3PO - Loaded numbers
//R2D2 - Exception nonogram loading
//BB-8 - Better Nonogram
//R4-17P -