package solver;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class Solver {
    public NonogramBoard nonogram;
    public List<Field[]>[] hor_lines;
    public List<Field[]>[] ver_lines;

    public List<Step> steps;
    public List<Step> stepsSCP;

    public Solver(NonogramBoard nono) {
        nonogram = nono;
        hor_lines = new ArrayList[nono.Height()];
        for (int i = 0; i < nono.Height(); i++) {
            hor_lines[i] = new ArrayList<>();
        }
        ver_lines = new ArrayList[nono.Width()];
        for (int i = 0; i < nono.Width(); i++) {
            ver_lines[i] = new ArrayList<>();
        }

        steps = new ArrayList<>();
        stepsSCP = new ArrayList<>();
    }

    public Solver(Solver solver) {
        copy(solver);
    }

    public void copy(Solver solver) {
        nonogram = new NonogramBoard(solver.nonogram);
        hor_lines = new ArrayList[solver.nonogram.Height()];
        for (int i = 0; i < solver.nonogram.Height(); i++) {
            hor_lines[i] = new ArrayList<>(solver.hor_lines[i]);
        }
        ver_lines = new ArrayList[solver.nonogram.Width()];
        for (int i = 0; i < solver.nonogram.Width(); i++) {
            ver_lines[i] = new ArrayList<>(solver.ver_lines[i]);
        }
        steps = new ArrayList<>(solver.steps);
    }

    private static boolean[] genShortArray(int cNums, int cLen) {
        boolean[] arr = new boolean[cLen];
        for (int i = 0; i < cNums; i++) {
            arr[i] = true;
        }
        return arr;
    }

    private static boolean[] nextShortArray(boolean[] arr, int cNums) {
        int skipped = 0;
        for (int i = arr.length - 1; i >= 0; i--) {
            if (arr[i] && i == arr.length - 1) {
                skipped++;
                if (skipped == cNums) return null;
            } else {
                if (arr[i]) {
                    if (!arr[i + 1]) {
                        for (int j = i; j < arr.length; j++) {
                            arr[j] = false;
                        }
                        for (int j = 0; j < skipped + 1; j++) {
                            arr[i + 1 + j] = true;
                        }
                        break;
                    } else {
                        skipped++;
                        if (skipped == cNums) return null;
                    }
                }
            }
        }
        return arr;
    }

    private static boolean generateLines(List list, List<Integer> nums, int len) {
        int cNums = nums.size();
        int cEmpty = len - Helper.sum(nums);
        int cFree = cEmpty - nums.size() + 1;
        int cLen = cFree + cNums;
        boolean[] arr = genShortArray(cNums, cLen); //Generate short array
        do {
            //TEST
            //System.out.println(FieldLine.string2(arr));
            //try {Thread.sleep(100);} catch (Exception e){}
            //^^^TEST^^^
            Field[] array = Helper.fieldLine(len);
            int numIndex = 0;
            int index = 0;
            for (int i = 0; i < cLen; i++) {
                if (arr[i]) {
                    for (int j = 0; j < nums.get(numIndex); j++) {
                        array[index] = new Field(Field.FILLED);
                        index++;
                    }
                    numIndex++;
                    if (numIndex < cNums) {
                        array[index] = new Field(Field.EMPTY);
                        index++;
                    }

                } else {
                    array[index] = new Field(Field.EMPTY);
                    index++;
                }
            }
            list.add(array);
        } while (nextShortArray(arr, cNums) != null && cFree != 0);
        return !list.isEmpty();
    }

    private void generateFieldLines() {
        //System.out.println("generateFieldLines");
        for (int i = 0; i < nonogram.Height(); i++) {
            /*System.out.println("Gen horizontal: " + i);
            System.out.println(hor_lines[i]);
            System.out.println(nonogram.hor_numbers[i]);
            System.out.println(nonogram.Width());*/
            generateLines(hor_lines[i], nonogram.hor_numbers[i], nonogram.Width());
        }
        for (int i = 0; i < nonogram.Width(); i++) {
            generateLines(ver_lines[i], nonogram.ver_numbers[i], nonogram.Height());
        }
    }

    private static boolean deleteLines(List<Field[]> list, Field[] fieldLine, int len) {
        //Check if fieldLine has some fields Filled
        /*for (int j = 0; j < len; j++){
            if (fieldLine[j])
        }*/
        //int test = list.size();

        boolean removeFlag = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            Field[] line = list.get(i);
            for (int j = 0; j < len; j++) {
                if ((fieldLine[j].type != Field.UNKNOWN) && (fieldLine[j].type != line[j].type)) {
                    /*if (test == 1) {
                        System.out.println("2*");
                        System.out.println(Helper.string(fieldLine));
                        System.out.println(Helper.string(line));
                        System.out.println(line[j].type);
                        System.out.println(fieldLine[j].type);
                    }*/
                    list.remove(i);
                    removeFlag = true;
                    break;
                }
            }
        }
        //System.out.println("TEST: " + test + " vs " + list.size());
        return removeFlag;
    }

    private boolean deleteFieldLines(boolean horizontal) {
        //System.out.println("deleteFieldLines");
        boolean deleteFlag = false;
        if (horizontal) {
            //System.out.println("Horizontal");
            for (int i = 0; i < nonogram.Height(); i++) {
                deleteFlag |= deleteLines(hor_lines[i], nonogram.getHorLine(i), nonogram.Width());
            }
        } else {
            //System.out.println("Vertical");
            for (int i = 0; i < nonogram.Width(); i++) {
                deleteFlag |= deleteLines(ver_lines[i], nonogram.getVerLine(i), nonogram.Height());
            }
        }
        return deleteFlag;
    }

    private static boolean removeLinesSymmetryLine(List<Field[]> list, int len) {
        //System.out.println("ELO");
        //Check if fieldLine has some fields Filled
        //int test = list.size();
        //System.out.println("list: " + list.size());

        boolean removeFlag = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            //System.out.println("ELO");
            Field[] line = list.get(i);
            for (int j = 0; j < len / 2; j++) {
                //System.out.println("F1: " + line[j].type + " F2: " + line[len-j-1].type);
                if (line[j].type != line[len - j - 1].type) {
                    //System.out.println("HERE");
                    list.remove(i);
                    removeFlag = true;
                    break;
                }
            }
        }
        //System.out.println("TEST: " + test + " vs " + list.size());
        return removeFlag;
    }

    private boolean removeFieldLinesSymmetryLine(boolean horizontal) {
        //System.out.println("deleteFieldLines");
        boolean removeFlag = false;
        if (!horizontal) {
            //System.out.println("Horizontal");
            for (int i = 0; i < nonogram.Height(); i++) {
                removeFlag |= removeLinesSymmetryLine(hor_lines[i], nonogram.Width());
            }
        } else {
            //System.out.println("Vertical");
            for (int i = 0; i < nonogram.Width(); i++) {
                removeFlag |= removeLinesSymmetryLine(ver_lines[i], nonogram.Height());
            }
        }
        return removeFlag;
    }

    private static int[] solveLines(List<Field[]> list, int len) {
        int[] sum = new int[len];
        for (int i = 0; i < len; i++) {
            sum[i] = 0;
        }

        //Check if fieldLine has some fields Filled
        /*if (list.size() == 1){
            return sum;
        }*/

        //Sum
        for (Field[] line : list) {
            for (int j = 0; j < len; j++) {
                sum[j] += line[j].type == Field.FILLED ? 1 : -1;
            }
        }
        //Check
        for (int j = 0; j < len; j++) {
            if (sum[j] != list.size() && sum[j] != -list.size()) {
                sum[j] = 0;
            }
        }
        return sum;
    }

    private boolean solveFieldLines(boolean horizontal) {
        //System.out.println("solveFieldLines");
        boolean solveFlag = false;
        if (horizontal) {
            for (int j = 0; j < nonogram.Height(); j++) {
                boolean localSolveFlag = false;
                //Getting solved lines
                int[] sum = solveLines(hor_lines[j], nonogram.Width());
                for (int i = 0; i < nonogram.Width(); i++) {
                    if (nonogram.board[i][j].type == Field.UNKNOWN) {
                        if (sum[i] > 0) {
                            nonogram.board[i][j].type = Field.FILLED_NEW;
                            solveFlag = true;
                            localSolveFlag = true;
                        }
                        if (sum[i] < 0) {
                            nonogram.board[i][j].type = Field.EMPTY_NEW;
                            solveFlag = true;
                            localSolveFlag = true;
                        }
                    }
                }
                if (localSolveFlag) {
                    Step step = new Step(true, j, nonogram.getHorLine(j));
                    for (int i = 0; i < nonogram.Width(); i++) {
                        if (nonogram.board[i][j].type == Field.FILLED_NEW) {
                            nonogram.board[i][j].type = Field.FILLED;
                        } else if (nonogram.board[i][j].type == Field.EMPTY_NEW) {
                            nonogram.board[i][j].type = Field.EMPTY;
                        }
                    }
                    steps.add(step);
                }
            }
        } else {
            for (int i = 0; i < nonogram.Width(); i++) {
                boolean localSolveFlag = false;
                int[] sum = solveLines(ver_lines[i], nonogram.Height());
                for (int j = 0; j < nonogram.Height(); j++) {
                    if (nonogram.board[i][j].type == Field.UNKNOWN) {
                        if (sum[j] > 0) {
                            nonogram.board[i][j].type = Field.FILLED_NEW;
                            solveFlag = true;
                            localSolveFlag = true;
                        }
                        if (sum[j] < 0) {
                            nonogram.board[i][j].type = Field.EMPTY_NEW;
                            solveFlag = true;
                            localSolveFlag = true;

                        }
                    }
                }
                if (localSolveFlag) {
                    Step step = new Step(false, i, nonogram.getVerLine(i));
                    for (int j = 0; j < nonogram.Height(); j++) {
                        if (nonogram.board[i][j].type == Field.FILLED_NEW) {
                            nonogram.board[i][j].type = Field.FILLED;
                        } else if (nonogram.board[i][j].type == Field.EMPTY_NEW) {
                            nonogram.board[i][j].type = Field.EMPTY;
                        }
                    }
                    steps.add(step);
                }
            }
        }
        return solveFlag;
    }

    public boolean isSolved() {
        return checkFilled() && checkSolved();
    }

    private boolean checkFilled() {
        for (Field[] line : nonogram.board) {
            for (Field field : line) {
                if (field.type == Field.UNKNOWN) return false;
            }
        }
        return true;
    }

    private boolean checkSolved() {
        NonogramBoard nono = NonogramBoard.generate(nonogram);
        //System.out.println(nono);

        try {
            if (nono.hor_numbers.length != nonogram.hor_numbers.length) return false;
            for (int i = 0; i < nono.hor_numbers.length; i++) {
                if (nono.hor_numbers[i].size() != nonogram.hor_numbers[i].size()) return false;
                for (int j = 0; j < nono.hor_numbers[i].size(); j++) {
                    if (!Objects.equals(nono.hor_numbers[i].get(j), nonogram.hor_numbers[i].get(j)))
                        return false;
                }
            }

            if (nono.ver_numbers.length != nonogram.ver_numbers.length) return false;
            for (int i = 0; i < nono.ver_numbers.length; i++) {
                if (nono.ver_numbers[i].size() != nonogram.ver_numbers[i].size()) return false;
                for (int j = 0; j < nono.ver_numbers[i].size(); j++) {
                    if (!Objects.equals(nono.ver_numbers[i].get(j), nonogram.ver_numbers[i].get(j)))
                        return false;
                }
            }
        } catch (IndexOutOfBoundsException e) {
            return false;
        }

        return true;
    }

    //Checks if horizontal and vertical nums sum to the same number
    private boolean checkNumSumError() {
        int sum = 0;
        for (List<Integer> nums : nonogram.hor_numbers) {
            for (int num : nums) {
                sum += num;
            }
        }
        for (List<Integer> nums : nonogram.ver_numbers) {
            for (int num : nums) {
                sum -= num;
            }
        }
        return sum != 0;
    }

    //Checks if nums
    private boolean checkNumError() {
        for (List<Integer> nums : nonogram.hor_numbers) {
            int sum = nums.size() - 1;
            for (int num : nums) {
                sum += num;
            }
            if (sum > nonogram.Width()) return true;
        }
        for (List<Integer> nums : nonogram.ver_numbers) {
            int sum = nums.size() - 1;
            for (int num : nums) {
                sum += num;
            }
            if (sum > nonogram.Height()) return true;
        }
        return false;
    }

    //Check for error at the begging
    public boolean checkFirstErrors() {
        return checkNumSumError() || checkNumError();
    }

    public int getFirstErrors() {
        return checkNumSumError() ? 1 : checkNumError() ? 2 : 0;
    }

    public boolean solve() {
        if (checkFirstErrors()) return false;
        boolean solved = solveLR(false);
        if (!solved) {
            //Solver basicSolver = new Solver(this);
            //solved = solveLR(true);
            //if (!solved) {
            //copy(basicSolver);
            solveCSP();
            //}

        }
        //Another solving method
        return solved;
    }

    public boolean solveLR(boolean symmetry) {
        if (symmetry) checkRemoveSymmetry();
        else generateFieldLines();

        //while (solveFieldLines() || deleteFieldLines());
        boolean changeFlag;
        do {
            changeFlag = solveFieldLines(true);
            changeFlag |= deleteFieldLines(false);
            changeFlag |= solveFieldLines(false);
            changeFlag |= deleteFieldLines(true);
        } while (changeFlag);

        return checkFilled() && checkSolved();
    }

    public static boolean checkSymmetryLine(List[] nums, List[] nums2) {
        for (int i = 0; i < nums.length; i++) {
            //System.out.println("Size1: " + nums[i].size() + " Size2: " + nums[nums.length-i-1].size());
            if (nums[i].size() != nums[nums.length - i - 1].size()) return false;
            for (int j = 0; j < nums[i].size(); j++) {
                //System.out.println("Num1: " + nums[i].get(j) + " Num2: " + nums[nums.length-i-1]);
                if (nums[i].get(j) != nums[nums.length - i - 1].get(j)) return false;
            }
        }

        for (List list : nums2) {
            //System.out.println("Size1: " + nums[i].size() + " Size2: " + nums[nums.length-i-1].size());
            for (int j = 0; j < list.size(); j++) {
                //System.out.println("Num1: " + nums[i].get(j) + " Num2: " + nums[nums.length-i-1]);
                if (list.get(j) != list.get(list.size() - j - 1)) return false;
            }
        }
        return true;
    }

    public static boolean checkSymmetryDiagonal(List[] horizontal, List[] vertical) {
        if (horizontal.length != vertical.length) return false;
        for (int i = 0; i < horizontal.length; i++) {
            //System.out.println("Size1: " + nums[i].size() + " Size2: " + nums[nums.length-i-1].size());
            if (horizontal[i].size() != vertical[i].size()) return false;
            for (int j = 0; j < horizontal[i].size(); j++) {
                //System.out.println("Num1: " + nums[i].get(j) + " Num2: " + nums[nums.length-i-1]);
                if (horizontal[i].get(j) != vertical[i].get(j)) return false;
            }
        }
        return true;
    }

    public boolean checkRemoveSymmetry() {
        boolean flag = false;
        //UP-DOWN SYMMETRY
        if (checkSymmetryLine(nonogram.hor_numbers, nonogram.ver_numbers)) {
            flag |= removeFieldLinesSymmetryLine(true);
            //System.out.println("UP-DOWN SYMMETRY");
        }
        //LEFT-RIGHT SYMMETRY
        if (checkSymmetryLine(nonogram.ver_numbers, nonogram.hor_numbers)) {
            flag |= removeFieldLinesSymmetryLine(false);
            //System.out.println("LEFT-RIGHT SYMMETRY");
        }
        //flag |=             checkSymmetryDiagonal(nonogram.hor_numbers, nonogram.ver_numbers);;
        return flag;
    }

    public boolean checkFieldLines(boolean horizontal) {
        if (horizontal) {
            for (int i = 0; i < nonogram.Height(); i++) {
                if (hor_lines[i].size() == 0) {
                    return true;
                }
            }
        } else {
            for (int i = 0; i < nonogram.Width(); i++) {
                if (ver_lines[i].size() == 0) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean solveCSP() {
        List<Step> tempSteps = new ArrayList<>();
        boolean[] foundSolve = new boolean[]{false};
        solvingLeftRight(this, 0, tempSteps, foundSolve);
        //System.out.println(stepsSCP.size());
        //System.out.println(counter);
        //System.out.println(counterTest);
        return foundSolve[0];
    }

    public void solvingLeftRight(Solver solver, int pos, List<Step> steps, boolean[] foundSolve) {
        if (foundSolve[0]) return;
        //System.out.println("newSteps: " + steps.size());
        //counterTest++;
        if (pos < nonogram.Width()) {
            for (Field[] line : solver.ver_lines[pos]) {
                Solver newSolver = new Solver(solver);
                List<Step> newSteps = new ArrayList<>(steps);

                Step newStep = Step.markLine(false, pos, line, newSolver.nonogram);
                if (newStep.containsNewField()) {
                    newSteps.add(newStep);
                }

                newSolver.deleteFieldLines(true);
                if (!newSolver.checkFieldLines(true)) {
                    solvingLeftRight(newSolver, pos + 1, newSteps, foundSolve);
                }
            }
        } else {
            if (solver.checkFilled() && solver.checkSolved()) {
                foundSolve[0] = true;
                stepsSCP = steps;
                nonogram = solver.nonogram;
                //counter++;
            }
        }
    }

    //int counter;
    //int counterTest;

    public static void main(String[] args) throws FileNotFoundException {
        boolean magic = false;
        if (magic) {
            List<Integer> nums = new ArrayList<>();
            nums.add(4);//  nums.add(2); nums.add(3);
            List<Field[]> list = new ArrayList<>();
            Solver.generateLines(list, nums, 5);
            System.out.println(list.size());
            for (Field[] fl : list) {
                //System.out.println(fl[4]);
                System.out.println(Helper.string(fl));
            }
        } else {
            NonogramBoard board = FromFile.GetBoard("C:\\Users\\szymo\\OneDrive\\Pulpit\\Solver\\Solver\\Board11.txt");
            //board.board[0][1].type = Field.FIELD_NEW;
            System.out.println(board);
            System.out.println("ver_numbers " + board.ver_numbers.length);
            System.out.println("hor_numbers " + board.hor_numbers.length);
            //System.out.println(board.board[0]);
            Solver solver = new Solver(board);
            if (solver.solve()) {
                System.out.println("!!!SOLVED!!!");
            }
            System.out.println(solver.nonogram);
            System.out.println(solver.steps.size());

            NonogramBoard nonogramBoard = new NonogramBoard(solver.nonogram.hor_numbers, solver.nonogram.ver_numbers);
            System.out.println(nonogramBoard);
            /*for (int i = 0; i < solver.steps.size(); i++){
                Step step = solver.steps.get(i);
                //System.out.println(Helper.string(step.values));
                Step.nextStep(nonogramBoard, step);
                try {Thread.sleep(1000 - i * 15);} catch (Exception ignored){}
                System.out.println(nonogramBoard);
            }
            Step.clearingStep(nonogramBoard);
            try {Thread.sleep(200);} catch (Exception ignored){}
            System.out.println(nonogramBoard);*/

            String temp = " ";
            int stepNum = 0;
            while (!temp.equals("exit")) {
                Scanner scanner = new Scanner(System.in);
                temp = scanner.nextLine();
                if (temp.equals("next") || temp.equals("n")) {
                    if (stepNum < solver.steps.size()) {
                        Step.nextStep(nonogramBoard, solver.steps.get(stepNum));
                        stepNum++;
                    } else {
                        Step.nextStep(nonogramBoard, solver.stepsSCP.get(stepNum - solver.steps.size()));
                        stepNum++;
                    }
                } else if (temp.equals("prev") || temp.equals("p")) {
                    stepNum--;
                    Step.prevStep(nonogramBoard, solver.steps.get(stepNum));
                }
                System.out.println(nonogramBoard);
            }
        }
    }
}
