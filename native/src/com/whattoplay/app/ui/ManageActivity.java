package com.whattoplay.app.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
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

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 我的打法：列表、新增、编辑、删除、导出/导入备份。
 */
public class ManageActivity extends Activity {

    private static final int REQ_EXPORT = 2001;
    private static final int REQ_IMPORT = 2002;

    private Store store;
    private LinearLayout list;
    private String pendingExport;
    private StrategyEditDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage);
        store = Store.get(this);
        list = (LinearLayout) findViewById(R.id.strategyList);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        TextView add = (TextView) findViewById(R.id.btnAdd);
        Ui.press(add);
        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.haptic(v);
                dialog = new StrategyEditDialog(ManageActivity.this, null, new Runnable() {
                    @Override
                    public void run() {
                        rebuild();
                    }
                });
                dialog.show();
            }
        });

        TextView export = (TextView) findViewById(R.id.btnExport);
        Ui.press(export);
        export.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.haptic(v);
                doExport();
            }
        });

        TextView imp = (TextView) findViewById(R.id.btnImport);
        Ui.press(imp);
        imp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.haptic(v);
                doImport();
            }
        });

        rebuild();
    }

    private int color(int id) {
        return getResources().getColor(id);
    }

    private void rebuild() {
        list.removeAllViews();
        List<Strategy> all = store.all();
        for (final Strategy s : all) {
            View card = getLayoutInflater().inflate(R.layout.item_strategy, list, false);
            ((TextView) card.findViewById(R.id.sName)).setText(s.displayName());

            ImageView thumb = (ImageView) card.findViewById(R.id.sThumb);
            if (s.hasImg()) {
                Img.load(thumb, s.img, true, Ui.dp(this, 100));
                thumb.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ViewerActivity.open(ManageActivity.this, s.img);
                    }
                });
            } else {
                thumb.setVisibility(View.GONE);
            }

            FlowLayout chips = (FlowLayout) card.findViewById(R.id.sChips);
            chips.removeAllViews();
            TextView noReq = (TextView) card.findViewById(R.id.sNoReq);
            if (s.req.isEmpty()) {
                noReq.setVisibility(View.VISIBLE);
            } else {
                noReq.setVisibility(View.GONE);
                for (String r : s.req) {
                    Faction f = Faction.byId(r);
                    if (f != null) chips.addView(Ui.chip(this, f, true));
                }
            }

            TextView edit = (TextView) card.findViewById(R.id.btnEdit);
            TextView del = (TextView) card.findViewById(R.id.btnDelete);
            edit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Ui.haptic(v);
                    dialog = new StrategyEditDialog(ManageActivity.this, s, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
                    dialog.show();
                }
            });
            del.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Ui.haptic(v);
                    confirmDelete(s);
                }
            });

            list.addView(card);
        }
    }

    private void confirmDelete(final Strategy s) {
        new AlertDialog.Builder(this)
                .setTitle("删除打法")
                .setMessage("确定删除「" + s.displayName() + "」吗？删除后不可恢复。")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        store.remove(s.id);
                        rebuild();
                        toast("已删除");
                    }
                })
                .show();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    /* ---------------- 导出 ---------------- */

    private void doExport() {
        pendingExport = store.exportJson();
        String name = "我的打法备份-"
                + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date()) + ".json";
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/json");
        i.putExtra(Intent.EXTRA_TITLE, name);
        try {
            startActivityForResult(i, REQ_EXPORT);
        } catch (Exception e) {
            toast("这个机型不支持选择保存位置");
        }
    }

    /* ---------------- 导入 ---------------- */

    private void doImport() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        try {
            startActivityForResult(i, REQ_IMPORT);
        } catch (Exception e) {
            toast("这个机型不支持选择文件");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // 新增/编辑弹窗里的选图结果先交给弹窗
        if (dialog != null && dialog.isShowing() && dialog.handleResult(requestCode, resultCode, data)) {
            return;
        }
        if (requestCode == REQ_EXPORT) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null && pendingExport != null) {
                OutputStream os = null;
                try {
                    os = getContentResolver().openOutputStream(data.getData());
                    os.write(pendingExport.getBytes("UTF-8"));
                    os.flush();
                    toast("备份已保存");
                } catch (Exception e) {
                    toast("保存失败，换个位置再试");
                } finally {
                    if (os != null) {
                        try {
                            os.close();
                        } catch (Exception ignored) {
                        }
                    }
                }
            }
            pendingExport = null;
            return;
        }
        if (requestCode == REQ_IMPORT) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                readAndImport(data.getData());
            }
        }
    }

    private void readAndImport(Uri uri) {
        InputStream in = null;
        try {
            in = getContentResolver().openInputStream(uri);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            int total = 0;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > 40 * 1024 * 1024) {
                    toast("备份文件太大，导入失败");
                    return;
                }
                bos.write(buf, 0, n);
            }
            String text = new String(bos.toByteArray(), "UTF-8");
            Store.ImportResult r = store.importJson(text);
            if (r.bad) {
                toast("这不是「我的打法」的备份文件");
                return;
            }
            rebuild();
            if (r.added == 0 && r.updated == 0) {
                toast("已经是最新的了，共 " + store.all().size() + " 套");
            } else {
                toast("导入完成：新增 " + r.added + "，更新 " + r.updated + "，跳过 " + r.skipped);
            }
        } catch (Exception e) {
            toast("读取文件失败");
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Exception ignored) {
                }
            }
        }
    }
}
