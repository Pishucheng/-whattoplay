package com.whattoplay.app.ui;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.whattoplay.app.R;
import com.whattoplay.app.data.Store;
import com.whattoplay.app.model.Faction;
import com.whattoplay.app.model.Strategy;
import com.whattoplay.app.util.Img;
import com.whattoplay.app.util.Ui;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 新增 / 编辑打法。选图走系统文件选择器，图片压缩后存进 App 私有目录。
 */
public class StrategyEditDialog extends Dialog {

    public static final int REQ_PICK = 3001;

    private final Activity host;
    private final Strategy editing;
    private final Runnable onSaved;

    private final List<String> req = new ArrayList<String>();
    private String pendingImg = "";
    private GridLayout reqGrid;
    private FrameLayout imgBox;

    public StrategyEditDialog(Activity host, Strategy strategy, Runnable onSaved) {
        super(host, R.style.EditDialog);
        this.host = host;
        this.editing = strategy;
        this.onSaved = onSaved;
        if (strategy != null) {
            req.addAll(strategy.req);
            pendingImg = strategy.img == null ? "" : strategy.img;
        }
    }

    public String pendingImgValue() {
        return pendingImg;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_edit);

        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(w.getAttributes());
            int screen = host.getResources().getDisplayMetrics().widthPixels;
            lp.width = Math.min((int) (screen * 0.92f), Ui.dp(host, 460));
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            lp.gravity = Gravity.CENTER;
            w.setAttributes(lp);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        ((TextView) findViewById(R.id.dlgTitle))
                .setText(editing == null ? R.string.dlg_add : R.string.dlg_edit);
        EditText inPlayer = (EditText) findViewById(R.id.inPlayer);
        EditText inName = (EditText) findViewById(R.id.inName);
        if (editing != null) {
            inPlayer.setText(editing.player);
            inName.setText(editing.name);
            inPlayer.setSelection(inPlayer.getText().length());
        }

        reqGrid = (GridLayout) findViewById(R.id.reqGrid);
        buildReqGrid();

        imgBox = (FrameLayout) findViewById(R.id.imgBox);
        renderImg();

        findViewById(R.id.btnDlgCancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        findViewById(R.id.btnDlgSave).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                save();
            }
        });
    }

    private void buildReqGrid() {
        reqGrid.removeAllViews();
        Faction[] all = Faction.values();
        for (int i = 0; i < all.length; i++) {
            final Faction f = all[i];
            final boolean on = req.contains(f.id);

            TextView cell = new TextView(host);
            cell.setText(f.label);
            cell.setTextSize(14f);
            cell.setGravity(Gravity.CENTER);
            cell.setTextColor(host.getResources().getColor(R.color.chipText));
            final GradientDrawable bg = Ui.roundRect(f.color(), Ui.dp(host, 12));
            bg.setStroke(Ui.dp(host, 2), on ? host.getResources().getColor(R.color.ring) : Color.TRANSPARENT);
            cell.setBackground(bg);
            cell.setAlpha(on ? 1f : 0.55f);

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(i / 2, 1f), GridLayout.spec(i % 2, 1f));
            lp.width = 0;
            lp.height = Ui.dp(host, 52);
            int m = Ui.dp(host, 5);
            lp.setMargins(m, m, m, m);
            cell.setLayoutParams(lp);

            cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (req.contains(f.id)) {
                        req.remove(f.id);
                    } else {
                        req.add(f.id);
                    }
                    buildReqGrid();
                }
            });
            reqGrid.addView(cell);
        }
    }

    private void renderImg() {
        imgBox.removeAllViews();
        if (pendingImg != null && pendingImg.length() > 0) {
            LinearLayout row = new LinearLayout(host);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);

            ImageView iv = new ImageView(host);
            int size = Ui.dp(host, 76);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(size, size);
            iv.setLayoutParams(ilp);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Img.load(iv, pendingImg, true, Ui.dp(host, 160));
            iv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ViewerActivity.open(host, pendingImg);
                }
            });
            row.addView(iv);

            LinearLayout acts = new LinearLayout(host);
            acts.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp.setMargins(Ui.dp(host, 12), 0, 0, 0);
            acts.setLayoutParams(alp);

            TextView change = ghostButton(host.getString(R.string.img_change));
            change.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    pick();
                }
            });
            TextView remove = ghostButton(host.getString(R.string.img_remove));
            remove.setTextColor(host.getResources().getColor(R.color.danger));
            remove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    pendingImg = "";
                    renderImg();
                }
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(host, 32));
            blp.bottomMargin = Ui.dp(host, 8);
            change.setLayoutParams(blp);
            remove.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(host, 32)));

            acts.addView(change);
            acts.addView(remove);
            row.addView(acts);
            imgBox.addView(row);
            return;
        }

        TextView pick = new TextView(host);
        pick.setText(host.getString(R.string.img_add));
        pick.setTextSize(14f);
        pick.setGravity(Gravity.CENTER);
        pick.setTextColor(host.getResources().getColor(R.color.textSecondary));
        pick.setBackgroundResource(R.drawable.bg_dashed);
        pick.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(host, 72)));
        pick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pick();
            }
        });
        imgBox.addView(pick);
    }

    private TextView ghostButton(String text) {
        TextView t = new TextView(host);
        t.setText(text);
        t.setTextSize(13f);
        t.setGravity(Gravity.CENTER);
        t.setTextColor(host.getResources().getColor(R.color.textSecondary));
        t.setBackgroundResource(R.drawable.bg_input);
        t.setPadding(Ui.dp(host, 14), 0, Ui.dp(host, 14), 0);
        return t;
    }

    private void pick() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/*");
        try {
            host.startActivityForResult(i, REQ_PICK);
        } catch (Exception e) {
            Toast.makeText(host, "这个机型不支持选择图片", Toast.LENGTH_SHORT).show();
        }
    }

    /** 由宿主 Activity 转发选图结果 */
    public boolean handleResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQ_PICK) return false;
        if (resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            InputStream in = null;
            try {
                in = host.getContentResolver().openInputStream(data.getData());
                String saved = Img.saveStream(host, in, 1400);
                if (saved.length() > 0) {
                    pendingImg = saved;
                    renderImg();
                } else {
                    Toast.makeText(host, "这张图读不出来，换一张试试", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(host, "读取图片失败", Toast.LENGTH_SHORT).show();
            } finally {
                if (in != null) {
                    try {
                        in.close();
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return true;
    }

    private void save() {
        EditText inPlayer = (EditText) findViewById(R.id.inPlayer);
        EditText inName = (EditText) findViewById(R.id.inName);
        String player = inPlayer.getText().toString().trim();
        String name = inName.getText().toString().trim();

        if (name.length() == 0) {
            Toast.makeText(host, "填一下打法名", Toast.LENGTH_SHORT).show();
            inName.requestFocus();
            return;
        }
        if (player.length() == 0) {
            Toast.makeText(host, "填一下棋手名", Toast.LENGTH_SHORT).show();
            inPlayer.requestFocus();
            return;
        }

        Store store = Store.get(host);
        Strategy s = editing == null ? new Strategy() : editing.copy();
        if (editing == null) s.id = Store.newId();
        s.player = player;
        s.name = name;
        s.req = new ArrayList<String>(req);
        s.img = pendingImg;
        store.upsert(s);

        if (onSaved != null) onSaved.run();
        dismiss();
    }
}
