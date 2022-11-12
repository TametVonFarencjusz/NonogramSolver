package solver;

import java.util.ArrayList;
import java.util.List;

public class NonogramBoard extends Board {
    public List<Integer>[] hor_numbers, ver_numbers;

    public NonogramBoard(List<Integer>[] hor_num, List<Integer>[] ver_num) {
        super(ver_num.length, hor_num.length);
        hor_numbers = hor_num;
        ver_numbers = ver_num;
    }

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
        String str = new String();
        //Vertical Numbers
        String[] stringArrayVer = Helper.toStringArray(ver_numbers, VerMaxLength);
        for (int i = 0; i < VerMaxLength; i++) {
            str += Helper.spaces(HorMaxLength + 1);
            for (int j = 0; j < Width(); j++) {
                str += stringArrayVer[j].charAt(i);
            }
            str += "\n";
        }
        //Top Border
        str += Helper.spaces(HorMaxLength);
        for (int i = 0; i < Width() + 1; i++) {
            str += "-";
        }
        str += "\n";
        //Horizontal Numbers + Board
        String[] stringArrayHor = Helper.toStringArray(hor_numbers, HorMaxLength);
        for (int j = 0; j < Height(); j++) {
            str += stringArrayHor[j] + "|";
            for (int i = 0; i < Width(); i++) {
                str += board[i][j];
            }
            str += "\n";
        }
        return str;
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
}
