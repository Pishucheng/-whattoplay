package com.whattoplay.app.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.whattoplay.app.model.Strategy;
import com.whattoplay.app.util.Img;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 打法存储：SharedPreferences 里存一个 JSON 数组，结构跟网页版的 localStorage 一致。
 */
public class Store {

    private static final String SP_NAME = "whattoplay";
    private static final String KEY_ITEMS = "items";
    private static final String KEY_SEEDVER = "seedver";
    private static final String SEED_VER = "6";

    private static Store INSTANCE;

    private final Context app;
    private final SharedPreferences sp;
    private List<Strategy> items;

    private Store(Context c) {
        app = c.getApplicationContext();
        sp = app.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        items = load();
    }

    public static synchronized Store get(Context c) {
        if (INSTANCE == null) INSTANCE = new Store(c);
        return INSTANCE;
    }

    public Context context() {
        return app;
    }

    public List<Strategy> all() {
        return new ArrayList<Strategy>(items);
    }

    public Strategy byId(String id) {
        for (Strategy s : items) {
            if (s.id.equals(id)) return s;
        }
        return null;
    }

    public void upsert(Strategy s) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id.equals(s.id)) {
                items.set(i, s);
                persist();
                return;
            }
        }
        items.add(s);
        persist();
    }

    public void remove(String id) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id.equals(id)) {
                items.remove(i);
                persist();
                return;
            }
        }
    }

    public static String newId() {
        return "u" + System.currentTimeMillis();
    }

    /** 9 套内置打法，图片走 res:，和网页版的预设一一对应 */
    public static List<Strategy> seed() {
        List<Strategy> list = new ArrayList<Strategy>();
        list.add(new Strategy("p1", "庄小鱼", "无阵营", new String[]{}, "res:p1"));
        list.add(new Strategy("p2", "班叔", "万爆守约", new String[]{"heluo", "riluohai"}, "res:p2"));
        list.add(new Strategy("p3", "昭君", "九五至尊", new String[]{"sanfen", "dahe"}, "res:p3"));
        list.add(new Strategy("p4", "班叔", "药瓶流", new String[]{"zhulu"}, "res:p4"));
        list.add(new Strategy("p5", "太乙", "盘古坐飞机", new String[]{"jianmu"}, "res:p5"));
        list.add(new Strategy("p6", "姜导", "激发周瑜", new String[]{"sanfen", "dahe"}, "res:p6"));
        list.add(new Strategy("p7", "嫦小娥", "建木双C", new String[]{"jianmu"}, "res:p7"));
        list.add(new Strategy("p8", "阿离", "伞妲己", new String[]{"heluo", "jianmu"}, "res:p8"));
        list.add(new Strategy("p9", "香香", "低价建木", new String[]{"jianmu"}, "res:p9"));
        list.add(new Strategy("p10", "班叔", "奶瓶流", new String[]{"sanfen", "zhulu", "dahe"}, "res:p10"));
        list.add(new Strategy("p11", "孙小宾", "三分倒转", new String[]{"sanfen", "riluohai"}, "res:p11"));
        list.add(new Strategy("p12", "姜导", "古币镜", new String[]{"heluo", "zhulu"}, "res:p12"));
        list.add(new Strategy("p13", "明先生", "山鬼召唤流", new String[]{"sanfen", "jianmu"}, "res:p13"));
        list.add(new Strategy("p14", "阿离", "伞狄仁杰", new String[]{"heluo"}, "res:p14"));
        list.add(new Strategy("p15", "阿离", "伞猫", new String[]{"heluo", "sanfen"}, "res:p15"));
        list.add(new Strategy("p16", "明先生", "泳池派对", new String[]{"riluohai", "dahe", "zhulu"}, "res:p16"));
        list.add(new Strategy("p17", "小妲己", "药瓶流", new String[]{"zhulu"}, "res:p17"));
        return list;
    }

    private List<Strategy> load() {
        String raw = sp.getString(KEY_ITEMS, null);
        if (raw == null || raw.length() == 0) {
            List<Strategy> fresh = seed();
            items = fresh;
            persist();
            sp.edit().putString(KEY_SEEDVER, SEED_VER).apply();
            return fresh;
        }
        List<Strategy> list = parse(raw);
        // 老版本存下来的旧名字就地改掉（幂等，用户自己改过的其它字段不动）
        boolean renamed = false;
        for (Strategy s : list) {
            if ("p16".equals(s.id) && "日落海".equals(s.player)) {
                s.player = "明先生";
                renamed = true;
            }
        }
        String ver = sp.getString(KEY_SEEDVER, null);
        if (!SEED_VER.equals(ver)) {
            // 换了一批预设：只补缺的内置 id，用户自己加的、改过的一律不动
            Set<String> ids = new HashSet<String>();
            for (Strategy s : list) ids.add(s.id);
            for (Strategy s : seed()) {
                if (!ids.contains(s.id)) list.add(s);
            }
            items = list;
            persist();
            sp.edit().putString(KEY_SEEDVER, SEED_VER).apply();
        } else if (renamed) {
            items = list;
            persist();
        }
        return list;
    }

    private List<Strategy> parse(String raw) {
        List<Strategy> list = new ArrayList<Strategy>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                Strategy s = Strategy.fromJson(o);
                if (s.name == null || s.name.length() == 0) continue;
                list.add(s);
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private void persist() {
        JSONArray arr = new JSONArray();
        for (Strategy s : items) arr.put(s.toJson());
        sp.edit().putString(KEY_ITEMS, arr.toString()).apply();
    }

    /* ---------------- 备份 ---------------- */

    public String exportJson() {
        JSONObject root = new JSONObject();
        try {
            root.put("app", "whattoplay");
            root.put("ver", SEED_VER);
            root.put("exportedAt", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(new Date()));
            JSONArray arr = new JSONArray();
            for (Strategy s : items) {
                JSONObject o = s.toJson();
                o.put("img", Img.toExport(app, s.img));
                arr.put(o);
            }
            root.put("items", arr);
        } catch (Exception ignored) {
        }
        return root.toString();
    }

    public static class ImportResult {
        public int added;
        public int updated;
        public int skipped;
        public boolean bad;
    }

    public ImportResult importJson(String text) {
        ImportResult r = new ImportResult();
        JSONArray arr = null;
        try {
            JSONObject root = new JSONObject(text);
            arr = root.optJSONArray("items");
            if (arr == null && text.trim().startsWith("[")) {
                arr = new JSONArray(text);
            }
        } catch (Exception e) {
            r.bad = true;
            return r;
        }
        if (arr == null) {
            r.bad = true;
            return r;
        }

        Set<String> builtin = new HashSet<String>();
        for (Strategy s : seed()) builtin.add(s.id);

        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            Strategy incoming = Strategy.fromJson(o);
            if (incoming.name == null || incoming.name.length() == 0) {
                r.skipped++;
                continue;
            }
            // 内置的那几条以本机为准：网页版存的是相对路径，原生版是资源名，互相覆盖会裂图
            if (builtin.contains(incoming.id) && byId(incoming.id) != null) {
                r.skipped++;
                continue;
            }
            incoming.img = Img.normalizeIncoming(app, incoming.img);
            Strategy old = byId(incoming.id);
            if (old == null) {
                if (incoming.id == null || incoming.id.length() == 0) incoming.id = newId();
                items.add(incoming);
                r.added++;
            } else {
                if (old.player.equals(incoming.player)
                        && old.name.equals(incoming.name)
                        && old.req.equals(incoming.req)
                        && old.img.equals(incoming.img)) {
                    r.skipped++;
                } else {
                    items.set(items.indexOf(old), incoming);
                    r.updated++;
                }
            }
        }
        persist();
        return r;
    }
}
