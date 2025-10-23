package bluetooth.gamepad;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class JoystickView extends View {

    private Paint bgPaint;
    private Paint knobPaint;
    private float centerX, centerY; // 画布中心
    private float knobX, knobY;      // 小球当前位置
    private float downX, downY;      // 按下时的位置（动态中心）
    private float baseRadius;
    private float knobRadius;
    private JoystickListener listener;

    private ValueAnimator reboundAnimator;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable longPressRunnable;

    private boolean longPressed = false;
    private static final float MOVE_THRESHOLD = 20f * 20f; // 多少像素以内算静止（平方）
    private static final int MOVE_DELAY = 400; // 长按时间ms
    private boolean hasMoved = false;
    private boolean isSingleClick = false; // 用于标记是否完成了单击
    private long lastClickTime = 0; // 上一次单击的时间
    private String knobLabel = "";  // 默认没有字母
    private Paint labelPaint;       // 用于绘制字母

    private static final int SINGLE_CLICK_TIME_LIMIT = 400; // 单击有效时间限制

    public JoystickView(Context context) {
        super(context);
        init();
    }

    public JoystickView(Context context, String label) {
        super(context);
        this.knobLabel = label;
        init();
    }


    public JoystickView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(Color.GRAY);
        bgPaint.setStyle(Paint.Style.STROKE);
        bgPaint.setStrokeWidth(15);

        knobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        knobPaint.setColor(Color.WHITE);
        knobPaint.setStyle(Paint.Style.FILL);

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(Color.BLACK);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setFakeBoldText(true);

    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        centerX = w / 2f;
        centerY = h / 2f;
        knobX = centerX;
        knobY = centerY;
        baseRadius = Math.min(w, h) / 2f * 0.7f;
        knobRadius = baseRadius * 0.4f;
        labelPaint.setTextSize(knobRadius); // 字母大小约为小球半径大小
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawCircle(centerX, centerY, baseRadius, bgPaint);
        canvas.drawCircle(knobX, knobY, knobRadius, knobPaint);
        if (knobLabel != null && !knobLabel.isEmpty()) {
            Paint.FontMetrics fontMetrics = labelPaint.getFontMetrics();
            float textBaseline = knobY - (fontMetrics.ascent + fontMetrics.descent) / 2;
            canvas.drawText(knobLabel, knobX, textBaseline, labelPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();

                // 判断是否为单击后的下一次触摸
                if (isSingleClick && System.currentTimeMillis() - lastClickTime <= SINGLE_CLICK_TIME_LIMIT) {
                    // 如果1秒内按下，立即触发长按
                    longPressed = true;
                    if (listener != null) {
                        listener.onJoystickLongPress(true);
                    }
                    knobPaint.setColor(Color.LTGRAY);
                    invalidate();

                } else {
                    startLongPressTimer(); // 否则开始计时等待长按
                }
                invalidate();
                return true;

            case MotionEvent.ACTION_MOVE:
                if (reboundAnimator != null && reboundAnimator.isRunning()) {
                    reboundAnimator.cancel();
                }

                float dx = event.getX() - downX;
                float dy = event.getY() - downY;
                float distance = dx * dx + dy * dy;

                if (!hasMoved) {
                    if (distance > MOVE_THRESHOLD) {
                        hasMoved = true;
                        cancelLongPressTimer(); // 移动时取消长按计时
                    }
                }

                float moveX = event.getX();
                float moveY = event.getY();

                // 限制摇杆不能超出圆盘半径
                float offsetX = moveX - downX;
                float offsetY = moveY - downY;
                float offsetDistanceSq = offsetX * offsetX + offsetY * offsetY;

                if (offsetDistanceSq > baseRadius * baseRadius) {
                    float ratio = baseRadius / (float) Math.sqrt(offsetDistanceSq);
                    offsetX *= ratio;
                    offsetY *= ratio;
                }

                knobX = centerX + offsetX;
                knobY = centerY + offsetY;

                notifyPosition();
                invalidate();
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                cancelLongPressTimer();
                // 记录单击状态（按下后没有移动，松开时就认为是单击）
                if (!hasMoved && !longPressed) {
                    isSingleClick = true;
                    lastClickTime = System.currentTimeMillis(); // 记录单击时间
                }
                if (longPressed && listener != null) {
                    listener.onJoystickLongPress(false); // 通知长按取消
                    longPressed = false;
                    isSingleClick = false;
                }
                if (listener != null) {
                    listener.onJoystickMoved(0, 0);
                }
                resetKnobColor();
                startReboundAnimation();

                return true;
        }
        return super.onTouchEvent(event);
    }

    public void setKnobLabel(String label) {
        this.knobLabel = label;
        invalidate();
    }

    private void startLongPressTimer() {
        longPressed = false;
        hasMoved = false;
        longPressRunnable = () -> {
            if (!hasMoved) {
                longPressed = true;
                if (listener != null) {
                    listener.onJoystickLongPress(true); // 长按开始
                }
                knobPaint.setColor(Color.LTGRAY);
                invalidate();
            }
        };
        handler.postDelayed(longPressRunnable, MOVE_DELAY);
    }

    private void cancelLongPressTimer() {
        if (longPressRunnable != null) {
            handler.removeCallbacks(longPressRunnable);
            longPressRunnable = null;
        }
    }

    private void resetKnobColor() {
        knobPaint.setColor(Color.WHITE);
        invalidate();
    }

    private void startReboundAnimation() {
        if (reboundAnimator != null) {
            reboundAnimator.cancel();
        }
        final float startX = knobX;
        final float startY = knobY;

        reboundAnimator = ValueAnimator.ofFloat(0f, 1f);
        reboundAnimator.setDuration(150);
        reboundAnimator.setInterpolator(new DecelerateInterpolator());
        reboundAnimator.addUpdateListener(animation -> {
            float t = (float) animation.getAnimatedValue();
            knobX = startX + (centerX - startX) * t;
            knobY = startY + (centerY - startY) * t;
            invalidate();
        });
        reboundAnimator.start();
    }

    private void notifyPosition() {
        if (listener != null) {
            float normalizedX = (knobX - centerX) / baseRadius;
            float normalizedY = (knobY - centerY) / baseRadius;
            listener.onJoystickMoved(normalizedX, normalizedY);
        }
    }

    public void setJoystickListener(JoystickListener listener) {
        this.listener = listener;
    }

    public interface JoystickListener {
        void onJoystickMoved(float xPercent, float yPercent);
        void onJoystickLongPress(boolean pressed);
    }
}
