package bluetooth.gamepad;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class CircleButtonView extends View {

    private Paint circlePaint, textPaint;
    private String text;
    private boolean isPressed = false;

    private OnPressStateChangeListener onPressStateChangeListener; // 统一的回调

    public CircleButtonView(Context context, String text) {
        super(context);
        this.text = text;
        init();
    }

    public CircleButtonView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.text = "A";
        init();
    }

    public CircleButtonView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.text = "A";
        init();
    }

    private void init() {
        circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        circlePaint.setColor(Color.GRAY);
        circlePaint.setStyle(Paint.Style.STROKE);
        circlePaint.setStrokeWidth(10);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(60);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float radius = Math.min(getWidth(), getHeight()) / 2f - 20;

        canvas.drawCircle(centerX, centerY, radius, circlePaint);

        textPaint.setColor(isPressed ? Color.GRAY : Color.WHITE);

        Paint.FontMetrics fontMetrics = textPaint.getFontMetrics();
        float textHeight = fontMetrics.bottom - fontMetrics.top;
        float textVerticalCenter = centerY + (textHeight / 2) - fontMetrics.bottom;
        canvas.drawText(text, centerX, textVerticalCenter, textPaint);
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

    public void setText(String text) {
        this.text = text;
        invalidate();
    }

    // 新版接口：统一一个方法
    public void setOnPressStateChangeListener(OnPressStateChangeListener listener) {
        this.onPressStateChangeListener = listener;
    }

    public interface OnPressStateChangeListener {
        void onPressStateChanged(View view, boolean isPressed);
    }
}
