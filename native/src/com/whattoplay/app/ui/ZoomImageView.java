package com.whattoplay.app.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;

/**
 * 可手势缩放的看图控件：
 *   - 双指捏合放大/缩小（以两指中心为焦点）
 *   - 放大后单指拖动平移，边界自动吸附
 *   - 双击在「适应屏幕」和「2.5 倍」之间切换，带过渡动画
 *
 * 只在看大图页面使用；首页和列表都是普通控件，不存在页面缩放。
 */
public class ZoomImageView extends ImageView {

    /** 相对「适应屏幕」的最大放大倍数 */
    private static final float MAX_FACTOR = 6f;
    /** 双击放大的倍数 */
    private static final float DOUBLE_TAP_FACTOR = 2.5f;

    private final Matrix matrix = new Matrix();
    private final Matrix animTarget = new Matrix();
    private final RectF rect = new RectF();
    private final float[] values = new float[9];

    private ScaleGestureDetector scaleDetector;
    private GestureDetector tapDetector;

    private float baseScale = 1f;
    private float minScale = 1f;
    private float maxScale = 1f;

    private float lastX;
    private float lastY;

    private ValueAnimator animator;

    public ZoomImageView(Context c) {
        super(c);
        init(c);
    }

    public ZoomImageView(Context c, android.util.AttributeSet attrs) {
        super(c, attrs);
        init(c);
    }

    public ZoomImageView(Context c, android.util.AttributeSet attrs, int defStyle) {
        super(c, attrs, defStyle);
        init(c);
    }

    private void init(Context c) {
        setScaleType(ScaleType.MATRIX);
        scaleDetector = new ScaleGestureDetector(c, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector d) {
                float cur = scale();
                if (cur <= 0f) return false;
                float k = d.getScaleFactor();
                float target = cur * k;
                if (target < minScale) k = minScale / cur;
                if (target > maxScale) k = maxScale / cur;
                if (k == 1f) return true;
                matrix.postScale(k, k, d.getFocusX(), d.getFocusY());
                constrain(matrix);
                setImageMatrix(matrix);
                return true;
            }
        });

        tapDetector = new GestureDetector(c, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                cancelAnim();
                float cur = scale();
                float target = cur > minScale * 1.05f
                        ? minScale
                        : Math.min(maxScale, minScale * DOUBLE_TAP_FACTOR);
                zoomTo(target, e.getX(), e.getY());
                return true;
            }
        });
    }

    @Override
    public void setImageDrawable(Drawable d) {
        super.setImageDrawable(d);
        post(new Runnable() {
            @Override
            public void run() {
                reset();
            }
        });
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        reset();
    }

    /** 让图片完整显示在控件里并居中 */
    private void reset() {
        Drawable d = getDrawable();
        if (d == null) return;
        int vw = getWidth() - getPaddingLeft() - getPaddingRight();
        int vh = getHeight() - getPaddingTop() - getPaddingBottom();
        if (vw <= 0 || vh <= 0) return;
        float dw = d.getIntrinsicWidth();
        float dh = d.getIntrinsicHeight();
        if (dw <= 0f || dh <= 0f) return;

        baseScale = Math.min(vw / dw, vh / dh);
        minScale = baseScale;
        // 本来就比屏幕小的图，放大 2 倍够看；大图最多放到 6 倍
        maxScale = baseScale * (baseScale >= 1f ? 2f : MAX_FACTOR);

        matrix.reset();
        matrix.setScale(baseScale, baseScale);
        matrix.postTranslate((vw - dw * baseScale) / 2f + getPaddingLeft(),
                (vh - dh * baseScale) / 2f + getPaddingTop());
        setImageMatrix(matrix);
    }

    private float scale() {
        matrix.getValues(values);
        return values[Matrix.MSCALE_X];
    }

    /** 把矩阵约束在可视范围内：比控件小就居中，比控件大就别露黑边 */
    private void constrain(Matrix m) {
        Drawable d = getDrawable();
        if (d == null) return;
        rect.set(0f, 0f, d.getIntrinsicWidth(), d.getIntrinsicHeight());
        m.mapRect(rect);
        float vw = getWidth();
        float vh = getHeight();
        float dx = 0f;
        float dy = 0f;
        if (rect.width() <= vw) {
            dx = (vw - rect.width()) / 2f - rect.left;
        } else if (rect.left > 0f) {
            dx = -rect.left;
        } else if (rect.right < vw) {
            dx = vw - rect.right;
        }
        if (rect.height() <= vh) {
            dy = (vh - rect.height()) / 2f - rect.top;
        } else if (rect.top > 0f) {
            dy = -rect.top;
        } else if (rect.bottom < vh) {
            dy = vh - rect.bottom;
        }
        if (dx != 0f || dy != 0f) m.postTranslate(dx, dy);
    }

    /** 以 (fx, fy) 为焦点缩放到 target 倍，带短动画 */
    private void zoomTo(float targetScale, float fx, float fy) {
        float cur = scale();
        if (cur <= 0f) return;
        float k = targetScale / cur;
        animTarget.set(matrix);
        animTarget.postScale(k, k, fx, fy);
        constrain(animTarget);
        animateTo(animTarget);
    }

    private void animateTo(Matrix target) {
        cancelAnim();
        final float[] from = new float[9];
        final float[] to = new float[9];
        matrix.getValues(from);
        target.getValues(to);
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(260);
        animator.setInterpolator(new DecelerateInterpolator(1.4f));
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                float t = (Float) a.getAnimatedValue();
                float[] v = new float[9];
                for (int i = 0; i < 9; i++) {
                    v[i] = from[i] + (to[i] - from[i]) * t;
                }
                matrix.setValues(v);
                setImageMatrix(matrix);
            }
        });
        animator.start();
    }

    private void cancelAnim() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        scaleDetector.onTouchEvent(e);
        tapDetector.onTouchEvent(e);

        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                cancelAnim();
                lastX = e.getX();
                lastY = e.getY();
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                lastX = e.getX(e.getActionIndex());
                lastY = e.getY(e.getActionIndex());
                break;
            case MotionEvent.ACTION_MOVE:
                if (!scaleDetector.isInProgress() && e.getPointerCount() == 1) {
                    float dx = e.getX() - lastX;
                    float dy = e.getY() - lastY;
                    if (dx != 0f || dy != 0f) {
                        matrix.postTranslate(dx, dy);
                        constrain(matrix);
                        setImageMatrix(matrix);
                    }
                    lastX = e.getX();
                    lastY = e.getY();
                }
                break;
            case MotionEvent.ACTION_POINTER_UP:
                // 抬起一根手指后，用剩下那根重新定位，避免拖动跳一下
                int idx = e.getActionIndex();
                int other = idx == 0 ? 1 : 0;
                lastX = e.getX(other);
                lastY = e.getY(other);
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                // 松手时如果还在放大状态，做一次边界回弹（双击动画进行中则不打扰）
                if (animator == null || !animator.isRunning()) {
                    constrain(matrix);
                    setImageMatrix(matrix);
                }
                break;
        }
        return true;
    }
}
