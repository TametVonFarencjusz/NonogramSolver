package com.example.solver;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import solver.Field;
import solver.NonogramBoard;

public class Var {
    public static Integer Width(){
        return nonogramBoard.Width();
    }
    public static Integer Height(){
        return nonogramBoard.Height();
    }

    public static List<Integer>[] hor = new List[10];
    public static List<Integer>[] ver = new List[10];
    static NonogramBoard nonogramBoard;

    static boolean Scanner = false;
    static Random rand = new Random();

    static ArrayList<Integer> randomIntList(int len, int max){
        ArrayList<Integer> arr = new ArrayList();
        for (int i = 0; i < len; i++){
            arr.add(rand.nextInt(max) + 1);
        }
        return arr;
    }

    static ArrayList<ArrayList<Integer>> randomIntListList(int len, int len2, int max){
        ArrayList<ArrayList<Integer>> arr = new ArrayList<ArrayList<Integer>>();
        for (int i = 0; i < len; i++){
            arr.add(randomIntList(rand.nextInt(len2) + 1, max));
        }
        return arr;
    }

    static void fillNonogram(){
        for (int i = 0; i < 10; i++){
            hor[i] = new ArrayList<>();
            ver[i] = new ArrayList<>();
        }
        hor[0].add(1); hor[0].add(1); hor[0].add(1); hor[0].add(1);
        hor[1].add(1); hor[1].add(1); hor[1].add(1); hor[1].add(1);
        hor[2].add(1); hor[2].add(1); hor[2].add(1); hor[2].add(1); hor[2].add(1);
        hor[3].add(2); hor[3].add(2); hor[3].add(1);
        hor[4].add(5);
        hor[5].add(3);
        hor[6].add(1); hor[6].add(3);
        hor[7].add(1); hor[7].add(1);
        hor[8].add(2); hor[8].add(1); hor[8].add(1);
        hor[9].add(5); hor[9].add(1); hor[9].add(1);

        ver[0].add(1);
        ver[1].add(1); ver[1].add(3);
        ver[2].add(2); ver[2].add(1); ver[2].add(2);
        ver[3].add(3); ver[3].add(1);
        ver[4].add(2); ver[4].add(3); ver[4].add(1);
        ver[5].add(6); ver[5].add(1);
        ver[6].add(2); ver[6].add(4); ver[6].add(1);
        ver[7].add(1); ver[7].add(1); ver[7].add(1);
        ver[8].add(2); ver[8].add(1);
        ver[9].add(1); ver[9].add(2);

    }
}
