package com.whattoplay.app.ui;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.TextView;

import com.whattoplay.app.R;
import com.whattoplay.app.data.Store;
import com.whattoplay.app.model.Faction;
import com.whattoplay.app.util.Ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 首页：选被禁的阵营 → 看结果。原生控件实现，没有 WebView，因此不存在页面缩放。
 */
public class MainActivity extends Activity {

    private final List<String> selected = new ArrayList<String>();
    private final Map<String, View> cards = new HashMap<String, View>();
    private final Map<String, GradientDrawable> bgs = new HashMap<String, GradientDrawable>();
    private final Map<String, TextView> checks = new HashMap<String, TextView>();
    private final Map<String, ValueAnimator> anims = new HashMap<String, ValueAnimator>();
    private final Map<String, Integer> strokeColors = new HashMap<String, Integer>();

    private TextView btnConfirm;
    private GradientDrawable confirmBg;
    private ValueAnimator confirmAnim;
    private int confirmColor;
    private Store store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        store = Store.get(this);

        buildGrid();

        btnConfirm = (TextView) findViewById(R.id.btnConfirm);
        confirmColor = color(R.color.disabledBg);
        confirmBg = Ui.roundRect(confirmColor, Ui.dp(this, 18));
        btnConfirm.setBackground(confirmBg);
        btnConfirm.setTextColor(color(R.color.disabledText));
        btnConfirm.setEnabled(false);
        Ui.press(btnConfirm);
        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selected.isEmpty()) return;
                Ui.haptic(v);
                new ResultSheet(MainActivity.this, new ArrayList<String>(selected),
                        store.all(), new Runnable() {
                    @Override
                    public void run() {
                        selected.clear();
                        updateStates(true);
                    }
                }).show();
            }
        });

        TextView manage = (TextView) findViewById(R.id.btnManage);
        Ui.press(manage);
        manage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ManageActivity.class));
            }
        });

        updateStates(false);
    }

    private int color(int id) {
        return getResources().getColor(id);
    }

    private void buildGrid() {
        GridLayout grid = (GridLayout) findViewById(R.id.factionGrid);
        Faction[] all = Faction.values();
        for (int i = 0; i < all.length; i++) {
            final Faction f = all[i];
            View cell = getLayoutInflater().inflate(R.layout.item_faction, grid, false);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(i / 2, 1f), GridLayout.spec(i % 2, 1f));
            lp.width = 0;
            lp.height = Ui.dp(this, 92);
            int m = Ui.dp(this, 6);
            lp.setMargins(m, m, m, m);
            cell.setLayoutParams(lp);

            GradientDrawable bg = Ui.roundRect(f.color(), Ui.dp(this, 22));
            bg.setStroke(Ui.dp(this, 3), Color.TRANSPARENT);
            cell.setBackground(bg);
            cell.setAlpha(0.62f);

            TextView name = (TextView) cell.findViewById(R.id.factionName);
            name.setText(f.label);
            name.setTextColor(color(R.color.chipText));

            TextView check = (TextView) cell.findViewById(R.id.factionCheck);
            check.setBackground(Ui.roundRect(color(R.color.ring), Ui.dp(this, 6)));
            check.setTextColor(color(R.color.bg));

            cards.put(f.id, cell);
            bgs.put(f.id, bg);
            checks.put(f.id, check);
            strokeColors.put(f.id, 0);

            Ui.press(cell);
            cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (selected.contains(f.id)) {
                        selected.remove(f.id);
                    } else {
                        selected.add(f.id);
                        // 最多两个，再点第三个就把最早的挤掉（与老版一致）
                        if (selected.size() > 2) selected.remove(0);
                        Ui.haptic(v);
                    }
                    updateStates(true);
                }
            });
            grid.addView(cell);
        }
    }

    private void updateStates(boolean animate) {
        final int ringColor = color(R.color.ring);
        for (final Faction f : Faction.values()) {
            final boolean on = selected.contains(f.id);
            final View cell = cards.get(f.id);
            final GradientDrawable bg = bgs.get(f.id);
            final TextView check = checks.get(f.id);

            cell.animate().alpha(on ? 1f : 0.62f).setDuration(animate ? 200 : 0).start();

            ValueAnimator running = anims.remove(f.id);
            if (running != null) running.cancel();

            int from = strokeColors.get(f.id);
            final int to = on ? ringColor : Color.TRANSPARENT;
            if (animate && from != to) {
                ValueAnimator va = ValueAnimator.ofObject(new ArgbEvaluator(), from, to);
                va.setDuration(200);
                va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator a) {
                        int c = (Integer) a.getAnimatedValue();
                        bg.setStroke(Ui.dp(MainActivity.this, 3), c);
                        strokeColors.put(f.id, c);
                    }
                });
                va.start();
                anims.put(f.id, va);
            } else {
                bg.setStroke(Ui.dp(this, 3), to);
                strokeColors.put(f.id, to);
            }

            if (on) {
                check.setVisibility(View.VISIBLE);
                if (animate) {
                    check.setScaleX(0.3f);
                    check.setScaleY(0.3f);
                    check.animate().scaleX(1f).scaleY(1f).setDuration(260)
                            .setInterpolator(new android.view.animation.OvershootInterpolator(3f)).start();
                } else {
                    check.setScaleX(1f);
                    check.setScaleY(1f);
                }
            } else {
                check.setVisibility(View.GONE);
            }
        }

        boolean ready = !selected.isEmpty();
        btnConfirm.setEnabled(ready);
        int fromColor = confirmColor;
        final int toColor = color(ready ? R.color.accent : R.color.disabledBg);
        final int fromText = btnConfirm.getCurrentTextColor();
        final int toText = color(ready ? R.color.onAccent : R.color.disabledText);

        if (confirmAnim != null) confirmAnim.cancel();
        if (animate && fromColor != toColor) {
            final ArgbEvaluator ev = new ArgbEvaluator();
            confirmAnim = ValueAnimator.ofFloat(0f, 1f);
            confirmAnim.setDuration(200);
            confirmAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator a) {
                    float k = (Float) a.getAnimatedValue();
                    confirmColor = (Integer) ev.evaluate(k, fromColor, toColor);
                    confirmBg.setColor(confirmColor);
                    btnConfirm.setTextColor((Integer) ev.evaluate(k, fromText, toText));
                }
            });
            confirmAnim.start();
        } else {
            confirmColor = toColor;
            confirmBg.setColor(toColor);
            btnConfirm.setTextColor(toText);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 从「我的打法」回来，内置数据可能被删改，这里不需要重绘阵营，但保持选中状态即可
    }
}
