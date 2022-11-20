package com.example.solver;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import solver.NonogramBoard;
import solver.Solver;

public class Var {
    public static Integer Width() {
        return nonogramBoard.Width();
    }

    public static Integer Height() {
        return nonogramBoard.Height();
    }

    public static int width;
    public static int height;

    public static List<Integer>[] hor;
    public static List<Integer>[] ver;
    public static NonogramBoard nonogramBoard;

    static Random rand = new Random();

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

    static String getInfoMessage(Solver solver) {
        if (solver.isSolved()) {
            if (solver.stepsSCP.isEmpty()) {
                return "Nonogram has exactly 1 solution";
            } else {
                return "Nonogram may have more than 1 solution";
            }
        } else {
            return "Nonogram have no solution";
        }
    }
}
