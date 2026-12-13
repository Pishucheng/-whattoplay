#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""把 wtp-web/index.html 打成「单文件离线版」与 WebView 版 assets。

和旧流程的区别：内置配图不再写进 seed 的 img 字段，
而是集中放进 window.__EMB__，localStorage 里只存 "emb:p16" 短标记。
原因：17 张 800px 图的 base64 约 6MB，超过 localStorage 5MB 配额，
setItem 抛 QuotaExceededError 会被 save() 吞掉，表现是「自己加的打法一刷新就没了」。
"""
import base64
import os
import re
import sys

WEB = "/workspace/wtp-web"
BIG_DIR = "/tmp/emb"          # 800px 内嵌大图（由素材缩出来，可重建）
OUT_OFFLINE = "/workspace/这把玩什么阵容-离线版.html"
OUT_ASSETS = "/workspace/wtp-android/assets/index.html"


def b64(path):
    with open(path, "rb") as f:
        return "data:image/jpeg;base64," + base64.b64encode(f.read()).decode()


def main():
    src = open(os.path.join(WEB, "index.html"), encoding="utf-8").read()

    ids = re.findall(r'id: "(p\d+)", player:', src)
    if not ids:
        sys.exit("没有找到 seed 条目，检查 index.html 是否改过结构")

    emb = {}
    for pid in ids:
        big = os.path.join(BIG_DIR, pid + ".jpg")
        thumb = os.path.join(WEB, "img", pid + "t.jpg")
        if not os.path.exists(big):
            sys.exit("缺图：" + big)
        if not os.path.exists(thumb):
            sys.exit("缺缩略图：" + thumb)
        emb[pid] = {"i": b64(big), "t": b64(thumb)}

    table = "window.__EMB__ = {" + ",".join(
        '%s:{i:"%s",t:"%s"}' % (k, v["i"], v["t"]) for k, v in emb.items()
    ) + "};\n"

    # seed 里的相对路径改成「优先取内嵌表」
    def repl(m):
        pid = m.group(1)
        return ('img: (EMB && EMB.%s.i) || "img/%s.jpg", '
                'thumb: (EMB && EMB.%s.t) || "img/%st.jpg"' % (pid, pid, pid, pid))

    out, cnt = re.subn(
        r'img: "img/(p\d+)\.jpg", thumb: "img/p\d+t\.jpg"', repl, src
    )
    if cnt != len(ids):
        sys.exit("seed 替换数量不符：%d / %d" % (cnt, len(ids)))

    # 单文件版不能留 manifest / apple-touch-icon，file:// 下会 404
    out = re.sub(r'\n\s*<link rel="manifest"[^>]*>', "", out)
    out = re.sub(r'\n\s*<link rel="apple-touch-icon"[^>]*>', "", out)

    # 注入 EMB 表：放在最后一个 <script> 的最前面
    idx = out.rfind("<script>")
    if idx < 0:
        sys.exit("找不到 <script>")
    idx += len("<script>")
    out = out[:idx] + "\n" + table + out[idx:]

    os.makedirs(os.path.dirname(OUT_ASSETS), exist_ok=True)
    for path in (OUT_OFFLINE, OUT_ASSETS):
        with open(path, "w", encoding="utf-8") as f:
            f.write(out)
        print("%-58s %.2f MB" % (path, os.path.getsize(path) / 1048576))

    print("内置条数: %d, EMB 表 %.2f MB" % (len(ids), len(table) / 1048576))


if __name__ == "__main__":
    main()
