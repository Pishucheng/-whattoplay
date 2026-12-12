package com.whattoplay.app.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Point;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.whattoplay.app.R;
import com.whattoplay.app.model.Faction;
import com.whattoplay.app.model.Strategy;
import com.whattoplay.app.util.Img;
import com.whattoplay.app.util.Ui;

import java.util.ArrayList;
import java.util.List;

/**
 * 结果面板：从底部弹出，列出还能玩 / 不能玩。
 */
public class ResultSheet extends Dialog {

    private final List<String> banned;
    private final List<Strategy> strategies;
    private final Runnable onReselect;
    private View panel;
    private ScrollView scroll;

    public ResultSheet(Context c, List<String> banned, List<Strategy> strategies, Runnable onReselect) {
        super(c, R.style.SheetDialog);
        this.banned = banned;
        this.strategies = strategies;
        this.onReselect = onReselect;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sheet_result);

        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.gravity = Gravity.BOTTOM;
        lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        getWindow().setAttributes(lp);
        setCanceledOnTouchOutside(true);

        panel = findViewById(R.id.sheetPanel);
        scroll = (ScrollView) findViewById(R.id.sheetScroll);

        try {
            fill();
        } catch (Throwable t) {
            // 兜底：任何意外都只提示，不让 App 闪退
            android.widget.Toast.makeText(getContext(), "结果加载失败：" + t,
                    android.widget.Toast.LENGTH_LONG).show();
        }

        TextView reselect = (TextView) findViewById(R.id.btnReselect);
        Ui.press(reselect);
        reselect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.haptic(v);
                if (onReselect != null) onReselect.run();
                dismiss();
            }
        });

        panel.post(new Runnable() {
            @Override
            public void run() {
                capHeight();
                panel.setTranslationY(panel.getHeight());
                panel.animate().translationY(0f).setDuration(320)
                        .setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f)).start();
            }
        });
    }

    /** 最多占屏幕 82%，超出的部分在面板内部滚动 */
    private void capHeight() {
        Point p = new Point();
        getWindow().getWindowManager().getDefaultDisplay().getSize(p);
        int max = (int) (p.y * 0.82f);
        int h = panel.getHeight();
        if (h > max) {
            int chrome = h - scroll.getHeight();          // 标题、标签、按钮等固定区域
            int target = Math.max(Ui.dp(getContext(), 120), max - chrome);
            ViewGroup.LayoutParams lp = scroll.getLayoutParams();
            lp.height = target;
            scroll.setLayoutParams(lp);
        }
    }

    private void fill() {
        Context c = getContext();
        LayoutInflater inflater = LayoutInflater.from(c);

        // 注意：bannedChips 是 FlowLayout（继承 ViewGroup），不能按 LinearLayout 强转
        ViewGroup chips = (ViewGroup) findViewById(R.id.bannedChips);
        chips.removeAllViews();
        for (String id : banned) {
            Faction f = Faction.byId(id);
            if (f != null) chips.addView(Ui.chip(c, f, false));
        }

        List<Strategy> playable = new ArrayList<Strategy>();
        List<Strategy> blocked = new ArrayList<Strategy>();
        for (Strategy s : strategies) {
            List<String> hits = new ArrayList<String>();
            for (String r : s.req) {
                if (banned.contains(r)) hits.add(Faction.labelOf(r));
            }
            if (hits.isEmpty()) playable.add(s);
            else blocked.add(s);
        }

        LinearLayout playList = (LinearLayout) findViewById(R.id.playableList);
        LinearLayout blockList = (LinearLayout) findViewById(R.id.blockedList);
        playList.removeAllViews();
        blockList.removeAllViews();

        findViewById(R.id.emptyHint).setVisibility(playable.isEmpty() ? View.VISIBLE : View.GONE);

        for (final Strategy s : playable) {
            View card = inflater.inflate(R.layout.item_playable, playList, false);
            ((TextView) card.findViewById(R.id.sName)).setText(s.displayName());
            FlowLayout flow = (FlowLayout) card.findViewById(R.id.sChips);
            flow.removeAllViews();
            if (s.req.isEmpty()) {
                TextView t = new TextView(c);
                t.setText("无限制");
                t.setTextSize(11f);
                t.setTextColor(c.getResources().getColor(R.color.textSecondary));
                flow.addView(t);
            } else {
                for (String r : s.req) {
                    Faction f = Faction.byId(r);
                    if (f != null) flow.addView(Ui.chip(c, f, true));
                }
            }

            ImageView thumb = (ImageView) card.findViewById(R.id.sThumb);
            if (s.hasImg()) {
                Img.load(thumb, s.img, true, Ui.dp(c, 120));
                View.OnClickListener open = new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Ui.haptic(v);
                        ViewerActivity.open(getContext(), s.img);
                    }
                };
                card.setOnClickListener(open);
                thumb.setOnClickListener(open);
                Ui.press(card);
            } else {
                thumb.setVisibility(View.GONE);
            }
            playList.addView(card);
        }

        for (Strategy s : blocked) {
            View card = inflater.inflate(R.layout.item_blocked, blockList, false);
            ((TextView) card.findViewById(R.id.sName)).setText(s.displayName());
            StringBuilder sb = new StringBuilder("因为 ");
            for (int i = 0; i < s.req.size(); i++) {
                String r = s.req.get(i);
                if (!banned.contains(r)) continue;
                if (sb.length() > 3) sb.append("、");
                sb.append(Faction.labelOf(r));
            }
            sb.append(" 被禁");
            ((TextView) card.findViewById(R.id.sReason)).setText(sb.toString());

            blockList.addView(card);
        }

        findViewById(R.id.blockedHeader).setVisibility(blocked.isEmpty() ? View.GONE : View.VISIBLE);
    }

}
