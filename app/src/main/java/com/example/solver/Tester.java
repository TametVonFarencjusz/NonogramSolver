package com.example.solver;

import java.util.ArrayList;
import java.util.List;

import solver.NonogramBoard;

public class Tester {
    static boolean fillNonogram(int style) {
        if (style == 0) {
            Var.hor = new List[10];
            Var.ver = new List[10];

            for (int i = 0; i < 10; i++) {
                Var.hor[i] = new ArrayList<>();
                Var.ver[i] = new ArrayList<>();
            }
            Var.hor[0].add(1);
            Var.hor[0].add(1);
            Var.hor[0].add(1);
            Var.hor[0].add(1);
            Var.hor[1].add(1);
            Var.hor[1].add(1);
            Var.hor[1].add(1);
            Var.hor[1].add(1);
            Var.hor[2].add(1);
            Var.hor[2].add(1);
            Var.hor[2].add(1);
            Var.hor[2].add(1);
            Var.hor[2].add(1);
            Var.hor[3].add(2);
            Var.hor[3].add(2);
            Var.hor[3].add(1);
            Var.hor[4].add(5);
            Var.hor[5].add(3);
            Var.hor[6].add(1);
            Var.hor[6].add(3);
            Var.hor[7].add(1);
            Var.hor[7].add(1);
            Var.hor[8].add(2);
            Var.hor[8].add(1);
            Var.hor[8].add(1);
            Var.hor[9].add(5);
            Var.hor[9].add(1);
            Var.hor[9].add(1);

            Var.ver[0].add(1);
            Var.ver[1].add(1);
            Var.ver[1].add(3);
            Var.ver[2].add(2);
            Var.ver[2].add(1);
            Var.ver[2].add(2);
            Var.ver[3].add(3);
            Var.ver[3].add(1);
            Var.ver[4].add(2);
            Var.ver[4].add(3);
            Var.ver[4].add(1);
            Var.ver[5].add(6);
            Var.ver[5].add(1);
            Var.ver[6].add(2);
            Var.ver[6].add(4);
            Var.ver[6].add(1);
            Var.ver[7].add(1);
            Var.ver[7].add(1);
            Var.ver[7].add(1);
            Var.ver[8].add(2);
            Var.ver[8].add(1);
            Var.ver[9].add(1);
            Var.ver[9].add(2);

            Var.nonogramBoard = new NonogramBoard(Var.hor, Var.ver);
        } else if (style == 1) {
            Var.hor = new List[5];
            Var.ver = new List[5];

            for (int i = 0; i < 5; i++) {
                Var.hor[i] = new ArrayList<>();
                Var.ver[i] = new ArrayList<>();
            }

            Var.hor[0].add(1);
            Var.hor[1].add(1);
            Var.hor[1].add(1);
            Var.hor[2].add(1);
            Var.hor[2].add(1);
            Var.hor[3].add(1);
            Var.hor[3].add(1);
            Var.hor[4].add(1);

            Var.ver[0].add(1);
            Var.ver[1].add(1);
            Var.ver[1].add(1);
            Var.ver[2].add(1);
            Var.ver[2].add(1);
            Var.ver[3].add(1);
            Var.ver[3].add(1);
            Var.ver[4].add(1);

            Var.nonogramBoard = new NonogramBoard(Var.hor, Var.ver);
        } else if (style == 2) {
            Var.hor = new List[5];
            Var.ver = new List[5];

            for (int i = 0; i < 5; i++) {
                Var.hor[i] = new ArrayList<>();
                Var.ver[i] = new ArrayList<>();
            }

            Var.hor[0].add(3);
            Var.hor[1].add(0);
            Var.hor[2].add(1);
            Var.hor[3].add(1);
            Var.hor[4].add(1);

            Var.ver[0].add(0);
            Var.ver[1].add(1);
            Var.ver[1].add(1);
            Var.ver[2].add(1);
            Var.ver[2].add(1);
            Var.ver[3].add(1);
            Var.ver[3].add(1);
            Var.ver[4].add(0);

            Var.nonogramBoard = new NonogramBoard(Var.hor, Var.ver);
        } else if (style == 3) {
            Var.hor = new List[5];
            Var.ver = new List[5];

            for (int i = 0; i < 5; i++) {
                Var.hor[i] = new ArrayList<>();
                Var.ver[i] = new ArrayList<>();
            }

            Var.hor[0].add(1);
            Var.hor[1].add(1);
            Var.hor[2].add(1);
            Var.hor[3].add(1);
            Var.hor[4].add(1);

            Var.ver[0].add(1);
            Var.ver[1].add(1);
            Var.ver[2].add(1);
            Var.ver[3].add(1);
            Var.ver[4].add(1);

            Var.nonogramBoard = new NonogramBoard(Var.hor, Var.ver);
        } else if (style == 4) {
            Var.hor = new List[5];
            Var.ver = new List[5];

            for (int i = 0; i < 5; i++) {
                Var.hor[i] = new ArrayList<>();
                Var.ver[i] = new ArrayList<>();
            }

            Var.hor[0].add(1);
            Var.hor[1].add(0);
            Var.hor[2].add(1);
            Var.hor[2].add(1);
            Var.hor[3].add(1);
            Var.hor[3].add(1);
            Var.hor[4].add(1);
            Var.hor[4].add(1);

            Var.ver[0].add(1);
            Var.ver[1].add(0);
            Var.ver[2].add(1);
            Var.ver[2].add(1);
            Var.ver[3].add(1);
            Var.ver[3].add(1);
            Var.ver[4].add(1);
            Var.ver[4].add(1);

            Var.nonogramBoard = new NonogramBoard(Var.hor, Var.ver);
        } else if (style == 5) {
            Var.hor = new List[25];
            Var.ver = new List[25];

            for (int i = 0; i < 25; i++) {
                Var.hor[i] = new ArrayList<>();
                Var.hor[i].add(25 - i);
                Var.ver[i] = new ArrayList<>();
                Var.ver[i].add(25 - i);
            }
            Var.nonogramBoard = new NonogramBoard(Var.hor, Var.ver);
        } else if (style == 6) {
            Var.hor = new List[30];
            Var.ver = new List[30];

            for (int i = 0; i < 30; i++) {
                Var.hor[i] = new ArrayList<>();
                Var.hor[i].add(30 - i);
                Var.ver[i] = new ArrayList<>();
                Var.ver[i].add(30 - i);
            }
            Var.nonogramBoard = new NonogramBoard(Var.hor, Var.ver);
        } else {
            return false;
        }
        return true;
    }
}
