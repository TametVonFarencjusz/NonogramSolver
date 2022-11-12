package solver;

import java.util.List;

public class Helper {
    public static int StringLength(List<Integer> list) {
        return myString(list).length();
    }

    public static String myString(List<Integer> list) {
        String str = list.toString();
        str = str.replace(" ", "");
        str = str.replace("[", "");
        str = str.replace("]", "");
        str = str.replace(",", " ");
        return str;
    }

    public static String spaces(int a) {
        if (a <= 0) return "";
        String str = "";
        ;
        for (int i = 0; i < a; i++) {
            str += " ";
        }
        return str;
    }

    public static String[] toStringArray(List<Integer>[] arr, int max) {
        String[] array = new String[arr.length];
        for (int i = 0; i < arr.length; i++) {
            array[i] = spaces(max - myString(arr[i]).length()) + myString(arr[i]);
        }
        return array;
    }

    public static Field[] fieldLine(int len) {
        Field[] line = new Field[len];
        for (int i = 0; i < len; i++) {
            line[i] = new Field(Field.UNKNOW);
        }
        return line;
    }

    public static String string(Field[] line) {
        StringBuilder str = new StringBuilder();
        for (Field f : line) {
            str.append(f.type == Field.FILLED ? "X" : f.type == Field.UNKNOW ? "?" : f.type == Field.EMPTY ? "-" : f.type == Field.FILLED_NEW ? "x" : "_");
        }
        return str.toString();
    }

    public static String string2(boolean[] line) {
        StringBuilder str = new StringBuilder();
        for (Boolean f : line) {
            str.append(f ? "1" : "0");
        }
        return str.toString();
    }

    public static int sum(List<Integer> nums) {
        int sum = 0;
        for (int num : nums) {
            sum += num;
        }
        return sum;
    }
}
