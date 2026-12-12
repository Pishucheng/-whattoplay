package com.whattoplay.app.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * 一套打法。
 * img 的三种形态：
 *   res:p3                内置图片（drawable-nodpi/p3.jpg）
 *   file:/data/.../x.jpg  用户自己选的图，存在私有目录
 *   data:image/...;base64 从备份里导入的图（读取时转存成 file:）
 */
public class Strategy {
    public String id;
    public String player;
    public String name;
    public List<String> req = new ArrayList<String>();
    public String img = "";

    public Strategy() {
    }

    public Strategy(String id, String player, String name, String[] req, String img) {
        this.id = id;
        this.player = player;
        this.name = name;
        this.img = img == null ? "" : img;
        if (req != null) {
            for (String r : req) this.req.add(r);
        }
    }

    /** 卡片、列表上显示的“棋手 · 打法” */
    public String displayName() {
        if (player == null || player.length() == 0) return name;
        if (name == null || name.length() == 0) return player;
        return player + " · " + name;
    }

    public boolean hasImg() {
        return img != null && img.length() > 0;
    }

    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        try {
            o.put("id", id);
            o.put("player", player == null ? "" : player);
            o.put("name", name == null ? "" : name);
            JSONArray arr = new JSONArray();
            for (String r : req) arr.put(r);
            o.put("req", arr);
            o.put("img", img == null ? "" : img);
        } catch (JSONException ignored) {
        }
        return o;
    }

    public static Strategy fromJson(JSONObject o) {
        Strategy s = new Strategy();
        s.id = o.optString("id", "");
        s.player = o.optString("player", "");
        s.name = o.optString("name", "");
        s.img = o.optString("img", "");
        JSONArray arr = o.optJSONArray("req");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                String v = arr.optString(i, "");
                if (v != null && v.length() > 0) s.req.add(v);
            }
        }
        return s;
    }

    public Strategy copy() {
        Strategy s = new Strategy();
        s.id = id;
        s.player = player;
        s.name = name;
        s.img = img;
        s.req = new ArrayList<String>(req);
        return s;
    }
}
