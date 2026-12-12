package com.whattoplay.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.Toast;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.OutputStream;

/**
 * 一个极简的 WebView 壳：把打包在 assets 里的单文件网页（配图已内嵌）当成 App 打开。
 * 不联网、不申请任何权限，数据依旧存在本机 WebView 的 localStorage 里。
 */
public class MainActivity extends Activity {

    private static final int REQ_PICK_FILE = 1001;
    private static final int REQ_SAVE_FILE = 1002;

    private WebView web;
    /** 网页里点了 <input type=file>，回调要等用户选完文件再回填 */
    private ValueCallback<Uri[]> filePathCallback;
    /** 导出备份时暂存内容，等用户选好保存位置再写盘 */
    private String pendingText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 沉浸式：状态栏透明、内容延伸到状态栏后面，状态栏区域直接是网页背景色
        Window win = getWindow();
        win.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        win.setStatusBarColor(Color.TRANSPARENT);
        int uiFlags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            uiFlags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR; // 浅色背景配深色图标
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            uiFlags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        win.getDecorView().setSystemUiVisibility(uiFlags);
        win.setNavigationBarColor(Color.parseColor("#FAF6F0"));

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#FAF6F0"));

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // 网页靠 localStorage 存打法
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        // 关掉双指缩放，和原版 App 的表现一致；看大图时网页自己有点按放大
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setUseWideViewPort(false);
        s.setTextZoom(100);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // 本地页面在壳内打开，外链交给系统浏览器
                if (url != null && url.startsWith("file://")) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (Exception ignored) {
                }
                return true;
            }
        });
        // WebView 默认不处理 <input type=file>，不接管的话点「添加图片」毫无反应
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;

                Intent intent;
                try {
                    intent = params.createIntent();
                } catch (Exception e) {
                    intent = new Intent(Intent.ACTION_GET_CONTENT);
                }
                intent.addCategory(Intent.CATEGORY_OPENABLE);

                String accept = "";
                String[] types = params.getAcceptTypes();
                if (types != null && types.length > 0 && types[0] != null) {
                    accept = types[0].toLowerCase();
                }
                if (accept.contains("image")) {
                    intent.setType("image/*");
                } else {
                    // 导入 json 备份：各家文件管理器对 application/json 的识别不一致，
                    // 收窄成 json 会出现整个列表都是灰的，这里放宽到全部由页面自己校验
                    intent.setType("*/*");
                }

                try {
                    startActivityForResult(intent, REQ_PICK_FILE);
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
                return true;
            }
        });

        // 网页「导出备份」在 WebView 里没法用 a.download，走这个桥接弹系统「保存到」
        web.addJavascriptInterface(new BackupBridge(), "AndroidApp");

        if (savedInstanceState == null) {
            web.loadUrl("file:///android_asset/index.html");
        } else {
            web.restoreState(savedInstanceState);
        }

        // 内容从屏幕顶开始，这里补回状态栏高度，标题不会被状态栏压住；
        // 用一层 FrameLayout 做 padding 比直接给 WebView 设 padding 更稳
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#FAF6F0"));
        root.setPadding(0, statusBarHeight(), 0, 0);
        root.addView(web, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    public class BackupBridge {
        @JavascriptInterface
        public void saveBackup(final String name, final String text) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    pendingText = text;
                    Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("application/json");
                    i.putExtra(Intent.EXTRA_TITLE, name == null ? "我的打法备份.json" : name);
                    try {
                        startActivityForResult(i, REQ_SAVE_FILE);
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "这个机型不支持选择保存位置", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    /** 状态栏高度，取不到就用 24dp 兜底 */
    private int statusBarHeight() {
        int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (id > 0) return getResources().getDimensionPixelSize(id);
        return Math.round(24 * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_SAVE_FILE) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null && pendingText != null) {
                OutputStream os = null;
                try {
                    os = getContentResolver().openOutputStream(data.getData());
                    os.write(pendingText.getBytes("UTF-8"));
                    os.flush();
                    Toast.makeText(this, "备份已保存", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(this, "保存失败，换个位置再试", Toast.LENGTH_LONG).show();
                } finally {
                    if (os != null) {
                        try { os.close(); } catch (Exception ignored) {}
                    }
                }
            }
            pendingText = null;
            return;
        }
        if (requestCode == REQ_PICK_FILE) {
            if (filePathCallback != null) {
                filePathCallback.onReceiveValue(
                        WebChromeClient.FileChooserParams.parseResult(resultCode, data));
                filePathCallback = null;
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && web != null && web.canGoBack()) {
            web.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (web != null) web.saveState(outState);
    }

    @Override
    protected void onDestroy() {
        if (filePathCallback != null) {
            filePathCallback.onReceiveValue(null);
            filePathCallback = null;
        }
        if (web != null) {
            web.setVisibility(View.GONE);
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
