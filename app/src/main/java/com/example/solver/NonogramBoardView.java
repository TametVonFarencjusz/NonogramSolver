package com.example.solver;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.List;

import solver.Step;

public class NonogramBoardView extends View {
    public int NUMMAX;

    public int selectedNumX = -1;
    public int selectedNumY = -1;

    public int stepLineHorizontal = -1;
    public int stepLineVertical = -1;

    private final int mainLineColor;
    private final int boardColor;
    private final int boardColor2;
    private final int numberColor;
    private final int fieldFilledColor;
    private final int fieldFilledNewColor;
    private final int fieldEmptyColor;
    private final int fieldEmptyNewColor;
    private final int fieldUnknownColor;
    private final int stepLineColor;

    private final boolean customizable;
    private final boolean debug = false;

    private final Paint MainLinePaint = new Paint();
    private final Paint StepLinePaint = new Paint();
    private final Paint HelpLinePaint = new Paint();
    private final Paint NumberPaint = new Paint();
    private final Paint SymbolPaint = new Paint();
    private final Paint backgroundPaint = new Paint();
    private final Paint fieldPaint = new Paint();


    private final Rect rect = new Rect();

    private int fieldSide;

    public NonogramBoardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        TypedArray a = context.getTheme().obtainStyledAttributes(attrs, R.styleable.NonogramBoardView, 0, 0);

        NUMMAX = Math.max(Var.nonogramBoard.longestHorizontalNumbers(), Var.nonogramBoard.longestVerticalNumbers());

        try {
            mainLineColor = a.getInteger(R.styleable.NonogramBoardView_mainLineColor, R.color.mainLineColor);
            boardColor = a.getInteger(R.styleable.NonogramBoardView_boardColor, R.color.boardColor);
            boardColor2 = a.getInteger(R.styleable.NonogramBoardView_boardColor2, R.color.boardColor2);
            numberColor = a.getInteger(R.styleable.NonogramBoardView_numberColor, R.color.numberColor);
            fieldFilledColor = a.getInteger(R.styleable.NonogramBoardView_fieldFilledColor, R.color.fieldFilledColor);
            fieldFilledNewColor = a.getInteger(R.styleable.NonogramBoardView_fieldFilledNewColor, R.color.fieldFilledColor);
            fieldEmptyColor = a.getInteger(R.styleable.NonogramBoardView_fieldEmptyColor, R.color.fieldEmptyColor);
            fieldEmptyNewColor = a.getInteger(R.styleable.NonogramBoardView_fieldEmptyNewColor, R.color.fieldEmptyNewColor);
            fieldUnknownColor = a.getInteger(R.styleable.NonogramBoardView_fieldUnknownColor, R.color.fieldUnknownColor);
            stepLineColor = a.getInteger(R.styleable.NonogramBoardView_stepLineColor, R.color.stepLineColor);
            customizable = a.getBoolean(R.styleable.NonogramBoardView_customizable, false);
        } finally {
            a.recycle();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        boolean isValid;
        float x = event.getX();
        float y = event.getY();
        int action = event.getAction();

        if (action == MotionEvent.ACTION_DOWN) {
            int selectedNumXOld = selectedNumX;
            int selectedNumYOld = selectedNumY;
            selectedNumX = (int) Math.floor(x / fieldSide);
            selectedNumY = (int) Math.floor(y / fieldSide);
            if (selectedNumX < NUMMAX && selectedNumY < NUMMAX) {
                selectedNumX = selectedNumXOld;
                selectedNumY = selectedNumYOld;
            } else if (selectedNumX >= /*Var.Width() +*/ NUMMAX && selectedNumY >= NUMMAX/* + Var.Height()*/) {
                selectedNumX = selectedNumXOld;
                selectedNumY = selectedNumYOld;
            } else if (selectedNumX == selectedNumXOld && selectedNumY == selectedNumYOld) {
                selectedNumX = -1;
                selectedNumY = -1;
            } else if (selectedNumX >= Var.width + NUMMAX || selectedNumY >= NUMMAX + Var.height) {
                selectedNumX = selectedNumXOld;
                selectedNumY = selectedNumYOld;
            }
            invalidate();

            isValid = true;
        } else {
            isValid = false;
        }
        return isValid;
    }

    @Override
    protected void onMeasure(int width, int height) {
        super.onMeasure(width, height);

        int dimension = Math.min(this.getMeasuredWidth(), this.getMeasuredHeight());
        setMeasuredDimension(dimension, dimension);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        fieldSide = Math.min(this.getWidth(), this.getHeight()) / Math.max(Var.Height() + NUMMAX, Var.Width() + NUMMAX);

        setDefault();
        if (debug) drawDebug(canvas);
        drawBackground(canvas);

        if (customizable) drawSelected(canvas);
        else drawFields(canvas);

        drawMainLines(canvas);
        drawHelpLines(canvas);

        if (!customizable) drawStepLines(canvas);

        drawNumbers(canvas);
    }

    private void setDefault() {
        setPaintLineDefault();
        setPaintStepLineDefault();
        setPaintLineDottedDefault();
        numberPaintSetDefault();
    }

    private int[] realSize() {
        return new int[]{(NUMMAX + Var.Width()) * fieldSide, (NUMMAX + Var.Height()) * fieldSide};
    }

    private int skipDist(int a) {
        return skipDist()[a];
    }

    private int[] skipDist() {
        return new int[]{fieldSide * NUMMAX, fieldSide * NUMMAX};
    }

    private void setPaintLineDefault() {
        MainLinePaint.setStyle(Paint.Style.STROKE);
        MainLinePaint.setStrokeWidth(Math.max(20 - Math.max(Var.Height(), Var.Width()), 2));
        MainLinePaint.setColor(mainLineColor);
        MainLinePaint.setAntiAlias(true);
    }

    private void setPaintStepLineDefault() {
        StepLinePaint.setStyle(Paint.Style.STROKE);
        StepLinePaint.setStrokeWidth(Math.max(20 - Math.max(Var.Height(), Var.Width()), 2));
        StepLinePaint.setColor(stepLineColor);
        StepLinePaint.setAntiAlias(true);
    }

    private void setPaintLineDottedDefault() {
        HelpLinePaint.setStyle(Paint.Style.FILL);
        HelpLinePaint.setStrokeWidth(Math.max(10 - Math.max(Var.Height(), Var.Width()) / 2, 1));
        HelpLinePaint.setPathEffect(new DashPathEffect(new float[]{2f, 2f}, 0f));
        HelpLinePaint.setColor(mainLineColor);
        HelpLinePaint.setAntiAlias(true);
    }

    private void numberPaintSetDefault() {
        NumberPaint.setTextSize(fieldSide * 0.7f);
        NumberPaint.setColor(numberColor);
        NumberPaint.setAntiAlias(true);
        NumberPaint.setStyle(Paint.Style.FILL);
    }

    private void symbolPaintSet(int type) {
        int[] color = new int[]{Color.BLACK, Color.WHITE, fieldFilledColor, Color.WHITE, Color.BLACK};
        //int[] color = new int[]{boardColor, boardColor2, fieldFilledColor, fieldFilledNewColor, fieldEmptyNewColor};
        SymbolPaint.setTextSize(fieldSide * 0.7f);
        //SymbolPaint.setColor((color[type + 2] * 2 + Color.BLACK + Color.WHITE) / 4);
        SymbolPaint.setColor(color[type + 2]);
        SymbolPaint.setAntiAlias(true);
        SymbolPaint.setStyle(Paint.Style.FILL);
    }

    private void backgroundPaintSet(int style) {
        int[] color = new int[]{boardColor, boardColor2, fieldFilledColor, fieldFilledNewColor, fieldEmptyNewColor};
        backgroundPaint.setColor(color[style]);
        backgroundPaint.setAntiAlias(true);
        backgroundPaint.setStyle(Paint.Style.FILL);
    }

    private void fieldPaintSet(int type) {
        int[] color = new int[]{fieldEmptyNewColor, fieldEmptyColor, fieldUnknownColor, fieldFilledColor, fieldFilledNewColor};
        fieldPaint.setColor(color[type + 2]);
        fieldPaint.setAntiAlias(true);
        fieldPaint.setStyle(Paint.Style.FILL);
    }

    private void drawBackground(Canvas canvas) {
        backgroundPaintSet(1);
        canvas.drawRect(skipDist()[0], 0, fieldSide * Var.Width() + skipDist()[0], skipDist()[1], backgroundPaint);
        canvas.drawRect(0, skipDist()[1], skipDist()[0], fieldSide * Var.Height() + skipDist()[1], backgroundPaint);
        backgroundPaintSet(0);
        canvas.drawRect(skipDist()[0], skipDist()[1], fieldSide * Var.Width() + skipDist()[0], fieldSide * Var.Height() + skipDist()[1], backgroundPaint);
    }

    private void drawSelected(Canvas canvas) {
        fieldPaintSet(2);
        canvas.drawRect(selectedNumX * fieldSide, selectedNumY * fieldSide, (selectedNumX + 1) * fieldSide, (selectedNumY + 1) * fieldSide, fieldPaint);
    }

    private void drawDebug(Canvas canvas) {
        backgroundPaintSet(4);
        canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);
    }

    private void drawSymbol(Canvas canvas, int type, int x1, int y1) {
        String[] symbol = new String[]{"✖", "✖", " ", "✔", "✔"};
        String text = symbol[type + 2];
        NumberPaint.getTextBounds(text, 0, text.length(), rect);
        canvas.drawText(text, x1 + (fieldSide - NumberPaint.measureText(text)) / 2 + skipDist()[0], y1 + fieldSide - (fieldSide - rect.height()) / 2 + skipDist()[1], SymbolPaint);
    }

    private void drawNumbers(Canvas canvas) {
        //Upper Nums
        for (int col = 0; col < Var.Width(); col++) {
            for (int num = 0; num < Var.ver[col].size(); num++) {
                String text = Integer.toString(Var.ver[col].get(Var.ver[col].size() - num - 1));
                NumberPaint.getTextBounds(text, 0, text.length(), rect);
                canvas.drawText(text, (col * fieldSide) + (fieldSide - NumberPaint.measureText(text)) / 2 + skipDist()[0], ((NUMMAX - num) * fieldSide) - (fieldSide - rect.height()) / 2, NumberPaint);
            }
        }
        //Left Nums
        for (int row = 0; row < Var.Height(); row++) {
            for (int num = 0; num < Var.hor[row].size(); num++) {
                String text = Integer.toString(Var.hor[row].get(Var.hor[row].size() - num - 1));
                NumberPaint.getTextBounds(text, 0, text.length(), rect);
                canvas.drawText(text, ((NUMMAX - num - 1) * fieldSide) + (fieldSide - NumberPaint.measureText(text)) / 2, ((row + 1) * fieldSide) - (fieldSide - rect.height()) / 2 + skipDist()[1], NumberPaint);
            }
        }
    }

    private void drawMainLines(Canvas canvas) {
        for (int col = 0; col < Var.Width() + 1; col++) {
            canvas.drawLine(fieldSide * col + skipDist()[0], 0, fieldSide * col + skipDist()[0], realSize()[1], MainLinePaint);
        }
        for (int row = 0; row < Var.Height() + 1; row++) {
            canvas.drawLine(0, fieldSide * row + skipDist()[1], realSize()[0], fieldSide * row + skipDist()[1], MainLinePaint);
        }
    }

    private void drawStepLines(Canvas canvas) {
        if (stepLineHorizontal >= 0) {
            canvas.drawLine(0, fieldSide * stepLineHorizontal + skipDist(1), realSize()[0], fieldSide * stepLineHorizontal + skipDist(1), StepLinePaint);
            canvas.drawLine(0, fieldSide * (stepLineHorizontal + 1) + skipDist(1), realSize()[0], fieldSide * (stepLineHorizontal + 1) + skipDist(1), StepLinePaint);
        } else if (stepLineVertical >= 0) {
            canvas.drawLine(fieldSide * stepLineVertical + skipDist(0), 0, fieldSide * stepLineVertical + skipDist()[0], realSize()[1], StepLinePaint);
            canvas.drawLine(fieldSide * (stepLineVertical + 1) + skipDist(0), 0, fieldSide * (stepLineVertical + 1) + skipDist()[0], realSize()[1], StepLinePaint);
        }
    }

    private void drawHelpLines(Canvas canvas) {
        setPaintLineDottedDefault();
        for (int col = 1; col < NUMMAX; col++) {
            canvas.drawLine(fieldSide * col, skipDist()[1], fieldSide * col, realSize()[1], HelpLinePaint);
        }
        for (int row = 1; row < NUMMAX; row++) {
            canvas.drawLine(skipDist()[0], fieldSide * row, realSize()[0], fieldSide * row, HelpLinePaint);
        }
    }

    private void drawFields(Canvas canvas) {
        for (int i = 0; i < Var.Width(); i++) {
            for (int j = 0; j < Var.Height(); j++) {
                fieldPaintSet(Var.nonogramBoard.board[i][j].type);

                //fieldPaintSet(Var.rand.nextInt(5) - 2);
                canvas.drawRect(i * fieldSide + skipDist(0), j * fieldSide + skipDist(1), (i + 1) * fieldSide + skipDist(0), (j + 1) * fieldSide + skipDist(1), fieldPaint);

                if (Var.colorBlind && Var.nonogramBoard.board[i][j].type != 0) {
                    symbolPaintSet(Var.nonogramBoard.board[i][j].type);
                    drawSymbol(canvas, Var.nonogramBoard.board[i][j].type, i * fieldSide, j * fieldSide);
                }
            }
        }
    }

    public void clearStepLine() {
        stepLineHorizontal = -1;
        stepLineVertical = -1;
    }

    public void setStepLine(Step step) {
        clearStepLine();
        if (step.isHorizontal) {
            stepLineHorizontal = step.line;
        } else {
            stepLineVertical = step.line;
        }
    }

    public boolean isNumSelected() {
        return selectedNumX > -1 && selectedNumY > -1;
    }

    public boolean isNumHorizontal() {
        return selectedNumX < NUMMAX;
    }

    public int selectedLine() {
        return isNumHorizontal() ? selectedNumY - NUMMAX : selectedNumX - NUMMAX;
    }

    public int selectedLinePosition() {
        return isNumHorizontal() ? selectedNumX : selectedNumY;
    }

    public void rebuildNUMMAX() {
        NUMMAX = 0;
        for (int i = 0; i < Var.ver.length; i++) {
            NUMMAX = Math.max(Var.ver[i].size(), NUMMAX);
        }
        for (int i = 0; i < Var.hor.length; i++) {
            NUMMAX = Math.max(Var.hor[i].size(), NUMMAX);
        }
        NUMMAX += 1;
    }

    public void setNumInNums(int num) {
        if (isNumSelected()) {
            int line = selectedLine();
            int pos = selectedLinePosition();
            setNumInNums2(isNumHorizontal() ? Var.hor : Var.ver, num, line, pos, NUMMAX);
            if ((isNumHorizontal() ? Var.hor : Var.ver)[line].size() >= NUMMAX) {
                NUMMAX++;
                selectedNumX++;
                selectedNumY++;
            }
        }
    }

    static void setNumInNums2(List<Integer>[] nums, int num, int line, int pos, int NUMMAX) {
        while (nums[line].size() < NUMMAX - pos) {
            nums[line].add(0, 0);
        }
        nums[line].set(pos - (NUMMAX - nums[line].size()), num);
    }

    public void removeSelectedNum() {
        if (isNumSelected()) {
            int line = selectedLine();
            int pos = selectedLinePosition();
            List<Integer>[] nums = isNumHorizontal() ? Var.hor : Var.ver;
            if (pos - (NUMMAX - nums[line].size()) < nums[line].size()) {
                nums[line].remove(pos - (NUMMAX - nums[line].size()));
            }
            deselect();
        }
    }

    public String getSelectedNum() {
        int line = selectedLine();
        int pos = selectedLinePosition();
        List<Integer>[] nums = isNumHorizontal() ? Var.hor : Var.ver;
        String str;
        try {
            str = nums[line].get(pos - (NUMMAX - nums[line].size())).toString();
        } catch (Exception e) {
            str = "";
        }
        return str;
    }

    public void deselect() {
        selectedNumX = -1;
        selectedNumY = -1;
    }
}
