package bluetooth.gamepad;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import java.util.HashSet;
import java.util.Set;

public class HatKeyView extends View {

    public interface OnDirectionListener {
        void onDirection(int direction, boolean isPressed);
    }

    public interface On8WayDirectionListener {
        void onDirection8Way(int direction8way);
    }


    public static final int DIR_UP = 2;
    public static final int DIR_DOWN = 6;
    public static final int DIR_LEFT = 4;
    public static final int DIR_RIGHT = 0;

    public static final int DIR_UP_RIGHT = 1;
    public static final int DIR_UP_LEFT = 3;
    public static final int DIR_DOWN_LEFT = 5;
    public static final int DIR_DOWN_RIGHT = 7;
    public static final int DIR_NULL = 8;

    private Paint circlePaint, arrowPaint, pressedArrowPaint;
    private Path arrowPath;
    private float centerX, centerY, radius;

    private Set<Integer> pressedDirections = new HashSet<>();
    private OnDirectionListener listener;
    private On8WayDirectionListener listener8Way;
    private int lastHatSwitchValue = DIR_NULL; // 初始8=未按


    public HatKeyView(Context context) {
        super(context);
        init();
    }

    public HatKeyView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public HatKeyView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        circlePaint.setColor(Color.GRAY);
        circlePaint.setStyle(Paint.Style.STROKE);
        circlePaint.setStrokeWidth(15);

        arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        arrowPaint.setColor(Color.WHITE);
        arrowPaint.setStyle(Paint.Style.FILL);

        pressedArrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pressedArrowPaint.setColor(Color.GRAY);
        pressedArrowPaint.setStyle(Paint.Style.FILL);

        arrowPath = new Path();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        centerX = getWidth() / 2f;
        centerY = getHeight() / 2f;
        radius = Math.min(centerX, centerY) - 20;

        canvas.drawCircle(centerX, centerY, radius, circlePaint);

        drawDirectionArea(canvas, DIR_UP, pressedDirections.contains(DIR_UP));
        drawDirectionArea(canvas, DIR_DOWN, pressedDirections.contains(DIR_DOWN));
        drawDirectionArea(canvas, DIR_LEFT, pressedDirections.contains(DIR_LEFT));
        drawDirectionArea(canvas, DIR_RIGHT, pressedDirections.contains(DIR_RIGHT));
    }

    private void drawDirectionArea(Canvas canvas, int direction, boolean pressed) {
        float blockLength = radius / 2.5f;
        float triangleHeight = radius / 4f;
        float offset = radius / 6f;
        float overlap = blockLength * 0.01f;
        Paint paint = pressed ? pressedArrowPaint : arrowPaint;

        arrowPath.reset();
        switch (direction) {
            case DIR_UP:
                canvas.drawRect(centerX - blockLength / 2, centerY - radius + offset,
                        centerX + blockLength / 2, centerY - radius + offset + blockLength, paint);
                arrowPath.moveTo(centerX - blockLength / 2, centerY - radius + offset - overlap + blockLength);
                arrowPath.lineTo(centerX + blockLength / 2, centerY - radius + offset - overlap + blockLength);
                arrowPath.lineTo(centerX, centerY - radius + offset - overlap + blockLength + triangleHeight);
                arrowPath.close();
                canvas.drawPath(arrowPath, paint);
                break;
            case DIR_DOWN:
                canvas.drawRect(centerX - blockLength / 2, centerY + radius - offset - blockLength,
                        centerX + blockLength / 2, centerY + radius - offset, paint);
                arrowPath.moveTo(centerX - blockLength / 2, centerY + radius - offset + overlap - blockLength);
                arrowPath.lineTo(centerX + blockLength / 2, centerY + radius - offset + overlap - blockLength);
                arrowPath.lineTo(centerX, centerY + radius - offset + overlap - blockLength - triangleHeight);
                arrowPath.close();
                canvas.drawPath(arrowPath, paint);
                break;
            case DIR_LEFT:
                canvas.drawRect(centerX - radius + offset, centerY - blockLength / 2,
                        centerX - radius + offset + blockLength, centerY + blockLength / 2, paint);
                arrowPath.moveTo(centerX - radius + offset - overlap + blockLength, centerY - blockLength / 2);
                arrowPath.lineTo(centerX - radius + offset - overlap + blockLength, centerY + blockLength / 2);
                arrowPath.lineTo(centerX - radius + offset - overlap + blockLength + triangleHeight, centerY);
                arrowPath.close();
                canvas.drawPath(arrowPath, paint);
                break;
            case DIR_RIGHT:
                canvas.drawRect(centerX + radius - offset - blockLength, centerY - blockLength / 2,
                        centerX + radius - offset, centerY + blockLength / 2, paint);
                arrowPath.moveTo(centerX + radius - offset + overlap - blockLength, centerY - blockLength / 2);
                arrowPath.lineTo(centerX + radius - offset + overlap - blockLength, centerY + blockLength / 2);
                arrowPath.lineTo(centerX + radius - offset - overlap - blockLength - triangleHeight, centerY);
                arrowPath.close();
                canvas.drawPath(arrowPath, paint);
                break;
        }
    }
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        int action = event.getAction();

        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                int newHatSwitchValue = detectDirection8Way(x, y);
                Set<Integer> newDirections = getDirectionsFrom8Way(newHatSwitchValue);

                // 处理4向
                if (!newDirections.equals(pressedDirections)) {
                    if (listener != null) {
                        for (int dir : pressedDirections) {
                            if (!newDirections.contains(dir)) {
                                listener.onDirection(dir, false);
                            }
                        }
                        for (int dir : newDirections) {
                            if (!pressedDirections.contains(dir)) {
                                listener.onDirection(dir, true);
                            }
                        }
                    }
                    pressedDirections = newDirections;
                    invalidate();
                }

                // 处理8向
                if (listener8Way != null && newHatSwitchValue != lastHatSwitchValue) {
                    listener8Way.onDirection8Way(newHatSwitchValue);
                    lastHatSwitchValue = newHatSwitchValue;
                }

                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (!pressedDirections.isEmpty()) {
                    if (listener != null) {
                        for (int dir : pressedDirections) {
                            listener.onDirection(dir, false);
                        }
                    }
                    pressedDirections.clear();
                    invalidate();
                }

                if (listener8Way != null && lastHatSwitchValue != DIR_NULL) {
                    listener8Way.onDirection8Way(DIR_NULL);
                    lastHatSwitchValue = DIR_NULL;
                }
                break;
        }

        return true;
    }


    private int detectDirection8Way(float x, float y) {
        float dx = x - centerX;
        float dy = y - centerY;
//        float distance = (float) Math.hypot(dx, dy);
//        if (distance > radius) return DIR_NULL; // 未触摸

        double angle = Math.toDegrees(Math.atan2(-dy, dx)); // y反向
        if (angle < 0) angle += 360;

        final double sector = 360.0 / 8; // 45°
        int direction = (int) ((angle + sector / 2) % 360 / sector); // 0~7

        return direction; // 0=右，1=右上，2=上 ... 7=右下
    }

    private Set<Integer> getDirectionsFrom8Way(int dir8Way) {
        Set<Integer> result = new HashSet<>();
        switch (dir8Way) {
            case 0: result.add(DIR_RIGHT); break;
            case 1: result.add(DIR_UP); result.add(DIR_RIGHT); break;
            case 2: result.add(DIR_UP); break;
            case 3: result.add(DIR_UP); result.add(DIR_LEFT); break;
            case 4: result.add(DIR_LEFT); break;
            case 5: result.add(DIR_DOWN); result.add(DIR_LEFT); break;
            case 6: result.add(DIR_DOWN); break;
            case 7: result.add(DIR_DOWN); result.add(DIR_RIGHT); break;
        }
        return result;
    }


    public void setOnDirectionListener(OnDirectionListener listener) {
        this.listener = listener;
    }

    public void setOn8WayDirectionListener(On8WayDirectionListener listener) {
        this.listener8Way = listener;
    }
}