package solver;

import androidx.annotation.NonNull;

public class Field {
    public int type;

    public Field() {
        type = UNKNOWN;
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

    public void makeNew() {
        if (type == EMPTY) {
            type = EMPTY_NEW;
        } else if (type == FILLED) {
            type = FILLED_NEW;
        }
    }

    public void makeUnNew() {
        if (type == EMPTY_NEW) {
            type = EMPTY;
        } else if (type == FILLED_NEW) {
            type = FILLED;
        }
    }

    public static final int UNKNOWN = 0;
    public static final int FILLED = 1;
    public static final int EMPTY = -1;
    public static final int FILLED_NEW = 2;
    public static final int EMPTY_NEW = -2;
}
