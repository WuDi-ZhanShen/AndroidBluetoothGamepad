package bluetooth.gamepad;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class RoundedRectButtonView extends View {

    private Paint rectPaint;
    private Paint textPaint;
    private RectF rectF;
    private float cornerRadius;
    private String text;
    private boolean isPressed = false;

    private OnPressStateChangeListener onPressStateChangeListener;

    public RoundedRectButtonView(Context context, String text) {
        super(context);
        this.text = text;
        init();
    }

    public RoundedRectButtonView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.text = "LT";
        init();
    }

    public RoundedRectButtonView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.text = "LT";
        init();
    }

    private void init() {
        rectPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        rectPaint.setColor(Color.GRAY);
        rectPaint.setStyle(Paint.Style.STROKE);
        rectPaint.setStrokeWidth(10);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(60);
        textPaint.setTextAlign(Paint.Align.CENTER);

        rectF = new RectF();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float halfStroke = rectPaint.getStrokeWidth() / 2f;
        rectF.set(halfStroke, halfStroke, w - halfStroke, h - halfStroke);
        cornerRadius = Math.min(w, h) / 8f; // corner radius is 1/8 of smaller dimension
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        // draw rounded rectangle border
        canvas.drawRoundRect(rectF, cornerRadius, cornerRadius, rectPaint);

        // set text color based on pressed state
        textPaint.setColor(isPressed ? Color.GRAY : Color.WHITE);

        // draw text centered
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textHeight = fm.bottom - fm.top;
        float textBaseline = centerY + (textHeight / 2f) - fm.bottom;
        canvas.drawText(text, centerX, textBaseline, textPaint);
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

    public void setOnPressStateChangeListener(OnPressStateChangeListener listener) {
        this.onPressStateChangeListener = listener;
    }

    public interface OnPressStateChangeListener {
        void onPressStateChanged(View view, boolean isPressed);
    }
}
