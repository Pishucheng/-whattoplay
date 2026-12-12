package com.whattoplay.app.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

/**
 * 按行自动换行的容器，用来放阵营小标签（原版同名控件的简化实现）。
 */
public class FlowLayout extends ViewGroup {

    private final int hGap;
    private final int vGap;

    public FlowLayout(Context context) {
        this(context, null);
    }

    public FlowLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        float d = context.getResources().getDisplayMetrics().density;
        hGap = Math.round(6 * d);
        vGap = Math.round(4 * d);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int available = widthSize - getPaddingLeft() - getPaddingRight();

        int x = 0;
        int y = 0;
        int rowHeight = 0;
        int maxRight = 0;

        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) continue;
            measureChild(child, MeasureSpec.makeMeasureSpec(available, MeasureSpec.AT_MOST),
                    heightMeasureSpec);
            int cw = child.getMeasuredWidth();
            int ch = child.getMeasuredHeight();
            if (x > 0 && x + cw > available) {
                y += rowHeight + vGap;
                x = 0;
                rowHeight = 0;
            }
            x += cw + hGap;
            maxRight = Math.max(maxRight, x - hGap);
            rowHeight = Math.max(rowHeight, ch);
        }

        int height = getPaddingTop() + getPaddingBottom() + y + rowHeight;
        setMeasuredDimension(widthSize, height);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int available = getWidth() - getPaddingLeft() - getPaddingRight();
        int x = getPaddingLeft();
        int y = getPaddingTop();
        int rowHeight = 0;

        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) continue;
            int cw = child.getMeasuredWidth();
            int ch = child.getMeasuredHeight();
            if (x > getPaddingLeft() && x + cw > getPaddingLeft() + available) {
                y += rowHeight + vGap;
                x = getPaddingLeft();
                rowHeight = 0;
            }
            child.layout(x, y, x + cw, y + ch);
            x += cw + hGap;
            rowHeight = Math.max(rowHeight, ch);
        }
    }
}
