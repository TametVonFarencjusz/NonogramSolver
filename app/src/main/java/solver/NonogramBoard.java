package solver;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class NonogramBoard extends Board {
    public List<Integer>[] hor_numbers, ver_numbers;

    public NonogramBoard(List<Integer>[] hor_num, List<Integer>[] ver_num) {
        super(ver_num.length, hor_num.length);
        hor_numbers = hor_num;
        ver_numbers = ver_num;
    }

    public NonogramBoard(NonogramBoard nonogramBoard) {
        super(nonogramBoard.Width(), nonogramBoard.Height());
        for (int i = 0; i < nonogramBoard.Width(); i++) {
            for (int j = 0; j < nonogramBoard.Height(); j++) {
                board[i][j] = new Field(nonogramBoard.board[i][j]);
            }
        }
        hor_numbers = new ArrayList[nonogramBoard.Height()];
        for (int i = 0; i < nonogramBoard.Height(); i++) {
            hor_numbers[i] = new ArrayList<>(nonogramBoard.hor_numbers[i]);
        }
        ver_numbers = new ArrayList[nonogramBoard.Width()];
        for (int i = 0; i < nonogramBoard.Width(); i++) {
            ver_numbers[i] = new ArrayList<>(nonogramBoard.ver_numbers[i]);
        }
    }

    @NonNull
    @Override
    public String toString() {
        int HorMaxLength = 0;
        for (List<Integer> nums : hor_numbers) {
            HorMaxLength = Math.max(HorMaxLength, Helper.StringLength(nums));
        }
        int VerMaxLength = 0;
        for (List<Integer> nums : ver_numbers) {
            VerMaxLength = Math.max(VerMaxLength, Helper.StringLength(nums));
        }
        StringBuilder str = new StringBuilder();
        //Vertical Numbers
        String[] stringArrayVer = Helper.toStringArray(ver_numbers, VerMaxLength);
        for (int i = 0; i < VerMaxLength; i++) {
            str.append(Helper.spaces(HorMaxLength + 1));
            for (int j = 0; j < Width(); j++) {
                str.append(stringArrayVer[j].charAt(i));
            }
            str.append("\n");
        }
        //Top Border
        str.append(Helper.spaces(HorMaxLength));
        for (int i = 0; i < Width() + 1; i++) {
            str.append("-");
        }
        str.append("\n");
        //Horizontal Numbers + Board
        String[] stringArrayHor = Helper.toStringArray(hor_numbers, HorMaxLength);
        for (int j = 0; j < Height(); j++) {
            str.append(stringArrayHor[j]).append("|");
            for (int i = 0; i < Width(); i++) {
                str.append(board[i][j]);
            }
            str.append("\n");
        }
        return str.toString();
    }

    public int longestHorizontalNumbers() {
        int max = 0;
        for (List list : hor_numbers) {
            max = Math.max(max, list.size());
        }
        return max;
    }

    public int longestVerticalNumbers() {
        int max = 0;
        for (List list : ver_numbers) {
            max = Math.max(max, list.size());
        }
        return max;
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
            ver_num[i] = new ArrayList<>();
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
                //counter = 0;
            } else if (ver_num[i].isEmpty()) {
                ver_num[i].add(0);
            }
        }
        //Generate Horizontal Numbers
        for (int j = 0; j < height; j++) {
            int counter = 0;
            hor_num[j] = new ArrayList<>();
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
                //counter = 0;
            } else if (hor_num[j].isEmpty()) {
                hor_num[j].add(0);
            }
        }
        return new NonogramBoard(hor_num, ver_num);
    }
}
