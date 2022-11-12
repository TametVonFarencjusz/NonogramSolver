package solver;

public class Step {
    public boolean isHorizontal;
    public int line;
    public Field[] values;

    public Step(boolean IsHorizontal, int LineNumber, Field[] Value) {
        isHorizontal = IsHorizontal;
        line = LineNumber;
        values = Value;
    }

    public static void clearingStep(NonogramBoard nonogram) {
        for (int i = 0; i < nonogram.Width(); i++) {
            for (int j = 0; j < nonogram.Height(); j++) {
                if (nonogram.board[i][j].type == Field.FILLED_NEW) {
                    nonogram.board[i][j].type = Field.FILLED;
                } else if (nonogram.board[i][j].type == Field.EMPTY_NEW) {
                    nonogram.board[i][j].type = Field.EMPTY;
                }
            }
        }
    }

    public static void nextStep(NonogramBoard nonogram, Step step) {
        clearingStep(nonogram);

        if (step.isHorizontal) {
            for (int i = 0; i < step.values.length; i++) {
                if (step.values[i].type == Field.FILLED_NEW || step.values[i].type == Field.EMPTY_NEW) {
                    nonogram.board[i][step.line].type = step.values[i].type;
                }
            }
        } else {
            for (int j = 0; j < step.values.length; j++) {
                if (step.values[j].type == Field.FILLED_NEW || step.values[j].type == Field.EMPTY_NEW) {
                    nonogram.board[step.line][j].type = step.values[j].type;
                }
            }
        }
    }

    public static void deleteLastStep(NonogramBoard nonogram) {
        for (int i = 0; i < nonogram.Width(); i++) {
            for (int j = 0; j < nonogram.Height(); j++) {
                if (nonogram.board[i][j].type == Field.FILLED_NEW || nonogram.board[i][j].type == Field.EMPTY_NEW) {
                    nonogram.board[i][j].type = Field.UNKNOW;
                }
            }
        }
    }

    public static void prevStep(NonogramBoard nonogram, Step previousStep) {
        deleteLastStep(nonogram);
        nextStep(nonogram, previousStep);
    }
}
