package solver;

import java.util.ArrayList;
import java.util.List;

public class Board {
    public Field[][] board;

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

    public Board(int width, int height) {
        board = new Field[width][height];
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                board[i][j] = new Field();
            }
        }
    }

    public void clear() {
        for (int i = 0; i < Width(); i++) {
            for (int j = 0; j < Height(); j++) {
                board[i][j].type = Field.UNKNOW;
            }
        }
    }

    public static NonogramBoard generate(Board board) {
        int width = board.board.length;
        int height = board.board[0].length;
        List<Integer>[] hor_num, ver_num;
        hor_num = new ArrayList[height];
        ver_num = new ArrayList[width];
        //Generate Vertical Numbers
        for (int i = 0; i < width; i++) {
            int counter = 0;
            ver_num[i] = new ArrayList<Integer>();
            for (int j = 0; j < height; j++) {
                if (board.board[i][j].type == Field.FILLED) {
                    counter++;
                } else {
                    if (counter > 0) {
                        ver_num[i].add(counter);
                        counter = 0;
                    }
                }
            }
            if (counter > 0) {
                ver_num[i].add(counter);
                counter = 0;
            } else if (ver_num[i].isEmpty()) {
                ver_num[i].add(0);
            }
        }
        //Generate Horizontal Numbers
        for (int j = 0; j < height; j++) {
            int counter = 0;
            hor_num[j] = new ArrayList<Integer>();
            for (int i = 0; i < width; i++) {
                if (board.board[i][j].type == Field.FILLED) {
                    counter++;
                } else {
                    if (counter > 0) {
                        hor_num[j].add(counter);
                        counter = 0;
                    }
                }
            }
            if (counter > 0) {
                hor_num[j].add(counter);
                counter = 0;
            } else if (hor_num[j].isEmpty()) {
                hor_num[j].add(0);
            }
        }
        return new NonogramBoard(hor_num, ver_num);
    }

    public void copy(Board brd) {
        for (int i = 0; i < Width(); i++) {
            for (int j = 0; j < Height(); j++) {
                board[i][j].type = brd.board[i][j].type;
            }
        }
    }
}
