package com.example.solver;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class NonogramBoardView extends View {
    private int NUMX = 3;
    private int NUMY = 3;

    private final int lineColor;
    private final int boardColor;
    private final int boardColor2;
    private final int numberColor;
    private final int fieldFilledColor;
    private final int fieldFilledNewColor;
    private final int fieldXColor;
    private final int XColor;

    private final Paint lineColorPaint = new Paint();
    private final Paint numberPaint = new Paint();
    private final Paint backgroundPaint = new Paint();
    private final Rect rectNumberPaint = new Rect();

    private int fieldSide;
    private int[] textSize;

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
        } finally {
            a.recycle();
        }
    }

    @Override
    protected void onMeasure(int width, int height){
        super.onMeasure(width, height);

        int dimension = Math.min(this.getMeasuredWidth(), this.getMeasuredHeight());
        fieldSide = dimension / Math.max(Var.Height + NUMX, Var.Width + NUMY);

        setMeasuredDimension(dimension, dimension);
    }

    private int skipDistX() {
        return fieldSide * NUMX;
    }

    private int skipDistY() {
        return fieldSide * NUMY;
    }

    @Override
    protected void onDraw(Canvas canvas){
        drawBackground(canvas);
        drawMainLines(canvas);
        drawHelpLines(canvas);
        drawNumbers(canvas);
    }

    private void setPaintLine() {
        lineColorPaint.setStyle(Paint.Style.STROKE);
        lineColorPaint.setStrokeWidth(Math.max(20 - Math.max(Var.Height, Var.Height), 2));
        lineColorPaint.setColor(lineColor);
        lineColorPaint.setAntiAlias(true);
    }

    private void setPaintLineDotted() {
        lineColorPaint.setStyle(Paint.Style.FILL);
        lineColorPaint.setStrokeWidth(Math.max(20 - Math.max(Var.Height, Var.Height), 2)/2);
        lineColorPaint.setPathEffect(new DashPathEffect(new float[] {5f,5f}, 0f));
        lineColorPaint.setColor(lineColor);
        lineColorPaint.setAntiAlias(true);
    }

    private void numberPaintSetDefault(){
        numberPaint.setTextSize(fieldSide * 0.7f);
        numberPaint.setColor(numberColor);
        numberPaint.setAntiAlias(true);
        numberPaint.setStyle(Paint.Style.FILL);
    }

    private void backgroundPaintSetDefault(int style){
        backgroundPaint.setColor(style == 0 ? boardColor : boardColor2);
        backgroundPaint.setAntiAlias(true);
        backgroundPaint.setStyle(Paint.Style.FILL);
    }

    private void drawBackground(Canvas canvas) {
        backgroundPaintSetDefault(1);
        canvas.drawRect(skipDistX(), 0, fieldSide * Var.Width + skipDistX(), skipDistY(), backgroundPaint);
        canvas.drawRect(0, skipDistY(), skipDistX(), fieldSide * Var.Height + skipDistY(), backgroundPaint);
        backgroundPaintSetDefault(0);
        canvas.drawRect(skipDistX(), skipDistY(), fieldSide * Var.Width + skipDistX(), fieldSide * Var.Height + skipDistX(), backgroundPaint);
    }

    private void drawNumbers(Canvas canvas){
        numberPaintSetDefault();
        for (int col = 0; col < Var.Width; col++){
            for (int num = 0; num < NUMX; num++) {
                String text = Integer.toString(col * col + num);
                numberPaintSetDefault();
                numberPaint.getTextBounds(text, 0, text.length(), rectNumberPaint);

                canvas.drawText(text, (col * fieldSide) + (fieldSide - numberPaint.measureText(text)) / 2 + skipDistX(), ((num + 1) * fieldSide) - (fieldSide - rectNumberPaint.height()) / 2, numberPaint);
            }
        }

        for (int row = 0; row < Var.Height + 1; row++){
            for (int num = 0; num < NUMY; num++) {
                String text = Integer.toString(row * row + num);
                numberPaintSetDefault();
                numberPaint.getTextBounds(text, 0, text.length(), rectNumberPaint);

                canvas.drawText(text, (num * fieldSide) + (fieldSide - numberPaint.measureText(text)) / 2, ((row + 1) * fieldSide) - (fieldSide - rectNumberPaint.height()) / 2 + skipDistY(), numberPaint);
            }
        }
    }

    private void drawMainLines(Canvas canvas){
        setPaintLine();
        for (int col = 0; col < Var.Width + 1; col++){
            canvas.drawLine(fieldSide * col + skipDistX(), 0, fieldSide * col + skipDistX(), getWidth(), lineColorPaint);
        }

        for (int row = 0; row < Var.Height + 1; row++){
            canvas.drawLine( 0,fieldSide * row + skipDistY(), getHeight(), fieldSide * row + skipDistY(), lineColorPaint);
        }
    }

    private void drawHelpLines(Canvas canvas){
        setPaintLineDotted();
        for (int col = 1; col < NUMX; col++){
            canvas.drawLine(fieldSide * col, skipDistY(), fieldSide * col, getWidth(), lineColorPaint);
        }

        for (int row = 1; row < NUMY; row++){
            canvas.drawLine( skipDistX(),fieldSide * row, getHeight(), fieldSide * row, lineColorPaint);
        }
    }
}
