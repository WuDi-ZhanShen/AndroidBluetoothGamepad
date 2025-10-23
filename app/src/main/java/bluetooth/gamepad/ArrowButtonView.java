package bluetooth.gamepad;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class ArrowButtonView extends View {

    public static final int DIRECTION_LEFT = 0;
    public static final int DIRECTION_RIGHT = 1;

    private Paint circlePaint, arrowPaint;
    private Path arrowPath;
    private boolean isPressed = false;
    private int direction = DIRECTION_LEFT;  // 默认左箭头

    private OnPressStateChangeListener onPressStateChangeListener;

    public ArrowButtonView(Context context, int direction) {
        super(context);
        this.direction = direction;
        init();
    }

    public ArrowButtonView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ArrowButtonView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        circlePaint.setColor(Color.GRAY);
        circlePaint.setStyle(Paint.Style.STROKE);
        circlePaint.setStrokeWidth(10);

        arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        arrowPaint.setColor(Color.WHITE);
        arrowPaint.setStyle(Paint.Style.FILL);

        arrowPath = new Path();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float radius = Math.min(getWidth(), getHeight()) / 2f - 20;

        canvas.drawCircle(centerX, centerY, radius, circlePaint);

        arrowPaint.setColor(isPressed ? Color.GRAY : Color.WHITE);

        float arrowBase = radius * 1.8f;   // 底边长度
        float arrowHeight = radius * 0.8f; // 高度

        float halfBase = arrowBase / 2f;
        float halfHeight = arrowHeight / 2f;

        arrowPath.reset();

        float p1x, p1y, p2x, p2y, p3x, p3y;

        if (direction == DIRECTION_LEFT) {
            // 初始坐标 (局部)
            p1x = -halfHeight; p1y = 0;               // 尖端
            p2x = halfHeight;  p2y = -halfBase / 2;   // 底边上
            p3x = halfHeight;  p3y = halfBase / 2;    // 底边下
        } else { // DIRECTION_RIGHT
            p1x = halfHeight;  p1y = 0;
            p2x = -halfHeight; p2y = -halfBase / 2;
            p3x = -halfHeight; p3y = halfBase / 2;
        }

        // 计算重心
        float gx = (p1x + p2x + p3x) / 3f;
        float gy = (p1y + p2y + p3y) / 3f;

        // 平移量
        float dx = centerX - gx;
        float dy = centerY - gy;

        // 平移后画
        arrowPath.moveTo(p1x + dx, p1y + dy);
        arrowPath.lineTo(p2x + dx, p2y + dy);
        arrowPath.lineTo(p3x + dx, p3y + dy);
        arrowPath.close();

        canvas.drawPath(arrowPath, arrowPaint);
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                isPressed = true;
                if (onPressStateChangeListener != null) {
                    onPressStateChangeListener.onPressStateChanged(this, true);
                }
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isPressed = false;
                if (onPressStateChangeListener != null) {
                    onPressStateChangeListener.onPressStateChanged(this, false);
                }
                invalidate();
                return true;
        }
        return super.onTouchEvent(event);
    }

    public void setDirection(int direction) {
        if (direction != DIRECTION_LEFT && direction != DIRECTION_RIGHT) {
            throw new IllegalArgumentException("Invalid direction");
        }
        this.direction = direction;
        invalidate();
    }

    public void setOnPressStateChangeListener(OnPressStateChangeListener listener) {
        this.onPressStateChangeListener = listener;
    }

    public interface OnPressStateChangeListener {
        void onPressStateChanged(View view, boolean isPressed);
    }
}
