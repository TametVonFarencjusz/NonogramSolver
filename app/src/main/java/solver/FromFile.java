package solver;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FromFile {
    public static void main(String[] args) {
        try {
            NonogramBoard board = FromFile.GetBoard("C:\\Users\\szymo\\OneDrive\\Pulpit\\Solver\\Solver\\Board2.txt");
            System.out.println(board);
        } catch (FileNotFoundException e) {
            System.out.println("Board not found");
        }
    }

    public static NonogramBoard GetBoard(String path) throws FileNotFoundException {
        File file = new File(path);
        Scanner scanner = new Scanner(file);
        //String str = scanner.nextLine();
        //String[] lines = str.split("\n");

        String[] VerNums = scanner.nextLine().split(";"); //Strings of
        String[] HorNums = scanner.nextLine().split(";"); //
        List<Integer>[] VerList = new List[VerNums.length];
        List<Integer>[] HorList = new List[HorNums.length];
        for (int i = 0; i < VerNums.length; i++) {
            List<Integer> list = new ArrayList<>();
            String[] nums = VerNums[i].split(",");
            for (String num : nums) {
                list.add(Integer.parseInt(num));
            }
            VerList[i] = list;
        }
        for (int i = 0; i < HorNums.length; i++) {
            List<Integer> list = new ArrayList<>();
            String[] nums = HorNums[i].split(",");
            for (String num : nums) {
                list.add(Integer.parseInt(num));
            }
            HorList[i] = list;
        }
        return new NonogramBoard(HorList, VerList);
    }

}
