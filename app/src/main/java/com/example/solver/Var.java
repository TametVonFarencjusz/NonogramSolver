package com.example.solver;

import java.util.ArrayList;
import java.util.Random;

public class Var {
    static Integer Width;
    static Integer Height;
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
}
