package com.whattoplay.app.model;

/**
 * 六个阵营。颜色取自原版 App：未选中时整格 alpha 0.62，选中时 1.0，所以看起来偏浅。
 */
public enum Faction {
    SANFEN("sanfen", "三分", 0xFFE8965A, 0xFFC97F4A),
    JIANMU("jianmu", "建木", 0xFF9B7EC8, 0xFF8A6DB8),
    DAHE("dahe", "大河", 0xFF6FAE7C, 0xFF5E9A6C),
    ZHULU("zhulu", "逐鹿", 0xFFA98467, 0xFF94715A),
    RILUOHAI("riluohai", "日落海", 0xFF6C9BC5, 0xFF5B87B2),
    HELUO("heluo", "河洛", 0xFFD07A7A, 0xFFB96A6A);

    public final String id;
    public final String label;
    public final int lightColor;
    public final int darkColor;

    Faction(String id, String label, int lightColor, int darkColor) {
        this.id = id;
        this.label = label;
        this.lightColor = lightColor;
        this.darkColor = darkColor;
    }

    public int color() {
        return lightColor;
    }

    public static Faction byId(String id) {
        if (id == null) return null;
        for (Faction f : values()) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }

    public static String labelOf(String id) {
        Faction f = byId(id);
        return f == null ? id : f.label;
    }
}
