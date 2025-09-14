package com.etna.pictionis.model;

public class DrawingData {
    private float x, y;
    private boolean isDrawing;

    public DrawingData(){}

    public DrawingData(float x, float y, boolean isDrawing){
        this.x = x;
        this.y = y;
        this.isDrawing = isDrawing;
    }

    public float getX(){ return x; }
    public float getY(){ return y; }
    public boolean isDrawing(){ return isDrawing; }
}
