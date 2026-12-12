package com.whattoplay.app.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.whattoplay.app.R;
import com.whattoplay.app.util.Img;

/**
 * 看大图：双指捏合缩放、放大后拖动、双击在适应屏幕与 2.5 倍之间切换。
 * 缩放只发生在这一页的图片控件内部，其它页面没有缩放能力。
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

    private ZoomImageView img;
    private TextView hint;
    private Bitmap bm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viewer);

        img = (ZoomImageView) findViewById(R.id.viewerImg);
        hint = (TextView) findViewById(R.id.tvHint);
        String src = getIntent().getStringExtra("img");

        bm = Img.bitmap(this, src, 2048);
        if (bm == null) {
            Toast.makeText(this, "这张图读不出来", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        img.setImageBitmap(bm);

        findViewById(R.id.btnClose).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        hint.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (hint != null) hint.animate().alpha(0f).setDuration(400).start();
            }
        }, 2600);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (img != null) img.setImageDrawable(null);
        if (bm != null) {
            bm.recycle();
            bm = null;
        }
    }
}
