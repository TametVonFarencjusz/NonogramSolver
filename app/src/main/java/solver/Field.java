package solver;

import androidx.annotation.NonNull;

public class Field {
    public int type;

    public Field() {
        type = UNKNOW;
    }

    public Field(int TYPE) {
        type = TYPE;
    }

    public Field(Field field) {
        type = field.type;
    }

    @NonNull
    @Override
    public String toString() {
        return type == EMPTY ? " " : type == EMPTY_NEW ? "#" : Integer.toString(type);
    }

    public static final int UNKNOW = 0;
    public static final int FILLED = 1;
    public static final int EMPTY = -1;
    public static final int FILLED_NEW = 2;
    public static final int EMPTY_NEW = -2;
}
