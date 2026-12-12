package com.whattoplay.app.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.whattoplay.app.R;
import com.whattoplay.app.util.Img;

/**
 * 看大图：默认适应屏幕，点一下切到原始尺寸（可上下拖动），再点还原。
 */
public class ViewerActivity extends Activity {

    public static void open(Context c, String img) {
        Intent i = new Intent(c, ViewerActivity.class);
        i.putExtra("img", img);
        if (!(c instanceof Activity)) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        c.startActivity(i);
    }

    private ImageView img;
    private TextView hint;
    private Bitmap bm;
    private boolean zoomed;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viewer);

        img = (ImageView) findViewById(R.id.viewerImg);
        hint = (TextView) findViewById(R.id.tvHint);
        String src = getIntent().getStringExtra("img");

        bm = Img.bitmap(this, src, 1600);
        if (bm == null) {
            Toast.makeText(this, "这张图读不出来", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        img.setImageBitmap(bm);
        applyZoom(false);

        img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyZoom(!zoomed);
            }
        });

        findViewById(R.id.btnClose).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void applyZoom(boolean on) {
        zoomed = on;
        int w = bm.getWidth();
        int h = bm.getHeight();
        FrameLayout.LayoutParams lp;
        if (on) {
            lp = new FrameLayout.LayoutParams(w, h);
            hint.setText("已放大到原始尺寸，拖动能上下看全图");
        } else {
            lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            hint.setText("点一下放大，再点还原");
        }
        lp.gravity = android.view.Gravity.CENTER;
        img.setLayoutParams(lp);
        hint.postDelayed(new Runnable() {
            @Override
            public void run() {
                hint.animate().alpha(0f).setDuration(300).start();
            }
        }, 1800);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bm != null) {
            bm.recycle();
            bm = null;
        }
    }
}
