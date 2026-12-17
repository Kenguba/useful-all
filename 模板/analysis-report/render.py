#!/usr/bin/env python3
"""分析报告卡生成器：读一份小 JSON，套 template.html，输出填好的 HTML 文件。
用法：render.py <spec.json> <out.html>
spec 字段：title, meta, verdict_class(ok|warn|bad), verdict_text,
rows: [[模块, 状态(pass|fail|skip), 过/挂, 备注], ...], foot
图标与样式都在模板与本脚本里，调用方只给数据，不再整段写 HTML（省 token）。
"""
import json, sys, html

ICONS = {
    "pass": '<svg width="16" height="16" viewBox="0 0 16 16"><circle cx="8" cy="8" r="7" fill="#2da44e"/><path d="M5 8.2 7.2 10.4 11 6" stroke="#fff" stroke-width="1.8" fill="none" stroke-linecap="round"/></svg>',
    "fail": '<svg width="16" height="16" viewBox="0 0 16 16"><circle cx="8" cy="8" r="7" fill="#cf222e"/><path d="M5.5 5.5 10.5 10.5M10.5 5.5 5.5 10.5" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/></svg>',
    "skip": '<svg width="16" height="16" viewBox="0 0 16 16"><circle cx="8" cy="8" r="7" fill="#bf8700"/><path d="M5 8h6" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/></svg>',
}
VERDICT_ICONS = {
    "ok": ICONS["pass"],
    "warn": '<svg width="16" height="16" viewBox="0 0 16 16"><path d="M8 2 15 13.5H1Z" fill="#bf8700"/><path d="M8 6v3.4" stroke="#fff" stroke-width="1.7" stroke-linecap="round"/><circle cx="8" cy="11.4" r="1" fill="#fff"/></svg>',
    "bad": ICONS["fail"],
}

def main():
    spec = json.load(open(sys.argv[1], encoding="utf-8"))
    tpl = open(__file__.rsplit("/", 1)[0] + "/template.html", encoding="utf-8").read()
    rows = "\n".join(
        '<tr><td>{}</td><td>{}</td><td class="n">{}</td><td>{}</td></tr>'.format(
            html.escape(str(r[0])), ICONS[r[1]], html.escape(str(r[2])), html.escape(str(r[3])))
        for r in spec["rows"])
    out = (tpl.replace("{{TITLE}}", html.escape(spec["title"]))
              .replace("{{META}}", html.escape(spec.get("meta", "")))
              .replace("{{VERDICT_CLASS}}", spec.get("verdict_class", "ok"))
              .replace("{{VERDICT_ICON}}", VERDICT_ICONS[spec.get("verdict_class", "ok")])
              .replace("{{VERDICT_TEXT}}", html.escape(spec.get("verdict_text", "")))
              .replace("{{ROWS}}", rows)
              .replace("{{FOOT}}", html.escape(spec.get("foot", ""))))
    open(sys.argv[2], "w", encoding="utf-8").write(out)
    print("wrote", sys.argv[2], len(out.encode()), "bytes")

if __name__ == "__main__":
    main()
