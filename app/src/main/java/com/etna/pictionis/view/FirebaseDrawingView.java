package com.etna.pictionis.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class FirebaseDrawingView extends View {
    private Paint paint;
    private Path path = new Path();
    private List<DrawingPoint> drawingPoints = new ArrayList<>();
    private DatabaseReference drawingRef;
    private boolean isDrawer = false;

    public FirebaseDrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setupPaint();
    }

    public void setGameId(String gameId) {
        drawingRef = FirebaseDatabase.getInstance().getReference("games")
                .child(gameId)
                .child("drawings");

        drawingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                drawingPoints.clear();
                for (DataSnapshot pointSnapshot : snapshot.getChildren()) {
                    DrawingPoint point = pointSnapshot.getValue(DrawingPoint.class);
                    if (point != null) {
                        drawingPoints.add(point);
                    }
                }
                invalidate();
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });

        drawingRef.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot snapshot, String previousChildName) {
                DrawingPoint point = snapshot.getValue(DrawingPoint.class);
                if (point != null) {
                    drawingPoints.add(point);
                    invalidate();
                }
            }

            @Override public void onChildChanged(DataSnapshot snapshot, String previousChildName) {}
            @Override public void onChildRemoved(DataSnapshot snapshot) {}
            @Override public void onChildMoved(DataSnapshot snapshot, String previousChildName) {}
            @Override public void onCancelled(DatabaseError error) {}
        });
    }

    private void setupPaint() {
        paint = new Paint();
        paint.setColor(0xFF000000);
        paint.setStrokeWidth(6f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setAntiAlias(true);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        path.reset();

        if (!drawingPoints.isEmpty()) {
            path.moveTo(drawingPoints.get(0).x, drawingPoints.get(0).y);
            for (DrawingPoint p : drawingPoints) {
                path.lineTo(p.x, p.y);
            }
        }

        canvas.drawPath(path, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isDrawer || drawingRef == null) return false;

        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                DrawingPoint downPoint = new DrawingPoint(x, y);
                drawingRef.push().setValue(downPoint);
                break;
            case MotionEvent.ACTION_MOVE:
                DrawingPoint movePoint = new DrawingPoint(x, y);
                drawingRef.push().setValue(movePoint);
                break;
        }
        return true;
    }

    public void setIsDrawer(boolean drawer) {
        this.isDrawer = drawer;
    }

    public static class DrawingPoint {
        public float x, y;

        public DrawingPoint() {}
        public DrawingPoint(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }
}
