package com.example.solver;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;

public class NonogramBoardView extends View {
    public int NUMX = 3;
    public int NUMY = 2;
    public int NUMADD = 0;

    private int selectedNumX = -1;
    private int selectedNumY = -1;

    private final int lineColor;
    private final int boardColor;
    private final int boardColor2;
    private final int numberColor;
    private final int fieldFilledColor;
    private final int fieldFilledNewColor;
    private final int fieldXColor;
    private final int XColor;
    private final boolean customizable;
    private final boolean debug = true;

    private final Paint MainLinePaint = new Paint();
    private final Paint HelpLinePaint = new Paint();
    private final Paint NumberPaint = new Paint();
    private final Paint backgroundPaint = new Paint();

    private final Rect rect = new Rect();

    private int fieldSide;

    public NonogramBoardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        TypedArray a = context.getTheme().obtainStyledAttributes(attrs, R.styleable.NonogramBoardView, 0, 0);

        try {
            lineColor = a.getInteger(R.styleable.NonogramBoardView_lineColor, 0);
            boardColor = a.getInteger(R.styleable.NonogramBoardView_boardColor, 0);
            boardColor2 = a.getInteger(R.styleable.NonogramBoardView_boardColor2, 0);
            numberColor = a.getInteger(R.styleable.NonogramBoardView_numberColor, 0);
            fieldFilledColor = a.getInteger(R.styleable.NonogramBoardView_fieldFilledColor, 0);
            fieldFilledNewColor = a.getInteger(R.styleable.NonogramBoardView_fieldFilledNewColor, 0);
            fieldXColor = a.getInteger(R.styleable.NonogramBoardView_fieldXColor, 0);
            XColor = a.getInteger(R.styleable.NonogramBoardView_XColor, 0);
            customizable = a.getBoolean(R.styleable.NonogramBoardView_customizable, false);
        } finally {
            a.recycle();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event){
        boolean isValid;

        float x = event.getX();
        float y = event.getY();

        int action = event.getAction();

        if (action == MotionEvent.ACTION_DOWN){
            selectedNumX = (int) Math.floor(x/fieldSide);
            selectedNumY = (int) Math.floor(y/fieldSide);
            if (selectedNumX < NUMX && selectedNumY < NUMY){
                selectedNumX = -1;
                selectedNumY = -1;
            } else if (selectedNumX >= Var.Width + NUMX || selectedNumY >= NUMY + Var.Height){
                selectedNumX = -1;
                selectedNumY = -1;
            } else {
                invalidate();
            }


            if (customizable){
                //CHaNGE VALUE
            }
            isValid = true;
        } else {
            isValid = false;
        }
        return isValid;
    }

    /*@Override
    public void invalidate(){
        int dimension = Math.min(this.getMeasuredWidth(), this.getMeasuredHeight());
        fieldSide = dimension / Math.max(Var.Height + NUMX, Var.Width + NUMY);
        setMeasuredDimension(dimension, dimension);
        super.invalidate();
    }*/

    @Override
    protected void onMeasure(int width, int height){
        super.onMeasure(width, height);

        int dimension = Math.min(this.getMeasuredWidth(), this.getMeasuredHeight());
        setMeasuredDimension(dimension, dimension);
    }

    @Override
    protected void onDraw(Canvas canvas){
        fieldSide = Math.min(this.getWidth(), this.getHeight()) / Math.max(Var.Height + NUMY, Var.Width + NUMX);

        setDefault();
        drawDebug(canvas);
        drawBackground(canvas);
        drawSelected(canvas);
        drawMainLines(canvas);
        drawHelpLines(canvas);
        drawNumbers(canvas);
    }

    private void setDefault() {
        setPaintLineDefault();
        setPaintLineDottedDefault();
        numberPaintSetDefault();
    }

    private int[] realSize(){
        return new int[] {(NUMX + Var.Width) * fieldSide, (NUMY + Var.Height) * fieldSide};
    }

    private int[] skipDist() {
        return new int[] {fieldSide * NUMX, fieldSide * NUMY};
    }
    
    private void setPaintLineDefault() {
        MainLinePaint.setStyle(Paint.Style.STROKE);
        MainLinePaint.setStrokeWidth(Math.max(20 - Math.max(Var.Height, Var.Width), 2));
        MainLinePaint.setColor(lineColor);
        MainLinePaint.setAntiAlias(true);
    }

    private void setPaintLineDottedDefault(){
        HelpLinePaint.setStyle(Paint.Style.FILL);
        HelpLinePaint.setStrokeWidth(Math.max(10 - Math.max(Var.Height, Var.Width)/2, 1));
        HelpLinePaint.setPathEffect(new DashPathEffect(new float[] {2f,2f}, 0f));
        HelpLinePaint.setColor(lineColor);
        HelpLinePaint.setAntiAlias(true);
    }

    private void numberPaintSetDefault(){
        NumberPaint.setTextSize(fieldSide * 0.7f);
        NumberPaint.setColor(numberColor);
        NumberPaint.setAntiAlias(true);
        NumberPaint.setStyle(Paint.Style.FILL);
    }

    private void backgroundPaintSet(int style){
        int[] color = new int[] {boardColor, boardColor2, fieldFilledColor, fieldFilledNewColor, fieldXColor};
        backgroundPaint.setColor(color[style]);
        backgroundPaint.setAntiAlias(true);
        backgroundPaint.setStyle(Paint.Style.FILL);
    }

    private void drawBackground(Canvas canvas) {
        backgroundPaintSet(1);
        canvas.drawRect(skipDist()[0], 0, fieldSide * Var.Width + skipDist()[0], skipDist()[1], backgroundPaint);
        canvas.drawRect(0, skipDist()[1], skipDist()[0], fieldSide * Var.Height + skipDist()[1], backgroundPaint);
        backgroundPaintSet(0);
        canvas.drawRect(skipDist()[0], skipDist()[1], fieldSide * Var.Width + skipDist()[0], fieldSide * Var.Height + skipDist()[1], backgroundPaint);
    }

    private void drawSelected(Canvas canvas) {
        backgroundPaintSet(2);
        canvas.drawRect(selectedNumX * fieldSide, selectedNumY * fieldSide, (selectedNumX + 1) * fieldSide, (selectedNumY + 1) * fieldSide, backgroundPaint);
    }

    private void drawDebug(Canvas canvas) {
        backgroundPaintSet(4);
        canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);
    }
    
    private void drawNumbers(Canvas canvas){
        //Upper Nums
        ArrayList<ArrayList<Integer>> numsY = Var.randomIntListList(Var.Width, NUMY, 5);
        for (int col = 0; col < Var.Width; col++){
            for (int num = 0; num < numsY.get(col).size(); num++) {
                String text = Integer.toString(numsY.get(col).get(num));
                NumberPaint.getTextBounds(text, 0, text.length(), rect);
                canvas.drawText(text, (col * fieldSide) + (fieldSide - NumberPaint.measureText(text)) / 2 + skipDist()[0], ((NUMY - num) * fieldSide) - (fieldSide - rect.height()) / 2, NumberPaint);
            }
        }
        //Left Nums
        ArrayList<ArrayList<Integer>> numsX = Var.randomIntListList(Var.Height, NUMX, 5);
        for (int row = 0; row < Var.Height ; row++){
            for (int num = 0; num < numsX.get(row).size(); num++) {
                String text = Integer.toString(numsX.get(row).get(num));
                NumberPaint.getTextBounds(text, 0, text.length(), rect);
                canvas.drawText(text, ((NUMX - num - 1) * fieldSide) + (fieldSide - NumberPaint.measureText(text)) / 2, ((row + 1) * fieldSide) - (fieldSide - rect.height()) / 2 + skipDist()[1], NumberPaint);
            }
        }
    }

    private void drawMainLines(Canvas canvas){
        setPaintLineDefault();
        for (int col = 0; col < Var.Width + 1; col++){
            canvas.drawLine(fieldSide * col + skipDist()[0], 0, fieldSide * col + skipDist()[0], realSize()[1], MainLinePaint);
        }

        for (int row = 0; row < Var.Height + 1; row++){
            canvas.drawLine( 0,fieldSide * row + skipDist()[1], realSize()[0], fieldSide * row + skipDist()[1], MainLinePaint);
        }
    }

    private void drawHelpLines(Canvas canvas){
        setPaintLineDottedDefault();
        for (int col = 1; col < NUMX; col++){
            canvas.drawLine(fieldSide * col, skipDist()[1], fieldSide * col, realSize()[1], HelpLinePaint);
        }

        for (int row = 1; row < NUMY; row++){
            canvas.drawLine( skipDist()[0],fieldSide * row, realSize()[0], fieldSide * row, HelpLinePaint);
        }
    }
    
    private int[] posNumY(int x, int y){
        return new int[] {fieldSide * x + skipDist()[0], fieldSide * y};
    }

    private int[] posNumX(int x, int y){
        return new int[] {fieldSide * x, fieldSide * y + skipDist()[1]};
    }

    private int[] posField(int x, int y){
        return new int[] {fieldSide * x + skipDist()[0], fieldSide * y + skipDist()[1]};
    }
}
