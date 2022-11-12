package solver;

import java.util.ArrayList;
import java.util.List;

public class Board {
    public Field[][] board;

    public Board(int width, int height) {
        board = new Field[width][height];
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                board[i][j] = new Field();
            }
        }
    }

    //int Width() {return ver_numbers.length;}
    //int Height() {return hor_numbers.length;}
    public int Width() {
        return board.length;
    }

    public int Height() {
        return board[0].length;
    }

    public Board set(int i, int j, Field field) {
        board[i][j] = field;
        return this;
    }

    public Field get(int i, int j) {
        return board[i][j];
    }

    public Field[] getVerLine(int a) {
        Field[] line = new Field[board.length];
        for (int i = 0; i < Height(); i++) {
            line[i] = new Field(board[a][i].type);
        }
        return line;
    }

    public Field[] getHorLine(int a) {
        Field[] line = new Field[board.length];
        for (int i = 0; i < Width(); i++) {
            line[i] = new Field(board[i][a].type);
        }
        return line;
    }

    public void clear() {
        for (int i = 0; i < Width(); i++) {
            for (int j = 0; j < Height(); j++) {
                board[i][j].type = Field.UNKNOW;
            }
        }
    }

    public void copy(Board brd) {
        for (int i = 0; i < Width(); i++) {
            for (int j = 0; j < Height(); j++) {
                board[i][j].type = brd.board[i][j].type;
            }
        }
    }
}
