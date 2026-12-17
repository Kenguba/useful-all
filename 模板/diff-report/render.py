#!/usr/bin/env python3
"""通用 Git 式 Diff 对比卡生成器（不绑定任何一种数据）。

两种用法：
1) spec 模式：python3 render.py spec.json out.html
   spec = {title, meta, summary, foot, split?, entries:[{label, before, after, split?}]}
   适用于：陈述句/笔记条目、代码文件、配置、清单、名单、价格表等任意文本对比。
2) 文件模式：python3 render.py --before 旧文件 --after 新文件 --out out.html
             [--title 标题] [--label 名字] [--split lines|br|auto]
   直接把两个文件做成一张 diff 卡。

split 模式：
- lines：只按换行切行（代码、配置、普通文本用这个，默认于文件模式）
- br：按 <br> 和换行切行（HTML 里用 <br> 排版的长文本用这个）
- auto：文本里有 <br> 就按 br，否则按 lines（spec 模式默认）
行号栏宽度按最大行号位数动态生成（模板里 --nw），不写死。
"""
import sys, json, re, html, difflib, pathlib, argparse

def split_lines(s, mode):
    if mode == 'br' or (mode == 'auto' and '<br' in s):
        return re.split(r'<br\s*/?>|\n', s)
    return s.split('\n')

def esc(s):
    return html.escape(s, quote=False)

def char_diff(a, b):
    sm = difflib.SequenceMatcher(None, a, b, autojunk=False)
    ao, bo = [], []
    for tag, i1, i2, j1, j2 in sm.get_opcodes():
        if tag == 'equal':
            ao.append(esc(a[i1:i2])); bo.append(esc(b[j1:j2]))
        else:
            if i2 > i1: ao.append(f"<strong>{esc(a[i1:i2])}</strong>")
            if j2 > j1: bo.append(f"<strong>{esc(b[j1:j2])}</strong>")
    return ''.join(ao), ''.join(bo)

def row(cls, sign, old_no, new_no, code_html):
    o = old_no if old_no is not None else ''
    n = new_no if new_no is not None else ''
    return (f'<div class="ln {cls}"><span class="no">{o}</span><span class="no">{n}</span>'
            f'<span class="sg">{sign}</span><span class="cd">{code_html}</span></div>')

def render_entry(e, default_split='auto'):
    label = e["label"]
    mode = e.get("split", default_split)
    A, B = split_lines(e["before"], mode), split_lines(e["after"], mode)
    sm = difflib.SequenceMatcher(None, A, B, autojunk=False)
    rows = []
    oi = ni = 1
    ndel = nadd = 0
    for tag, i1, i2, j1, j2 in sm.get_opcodes():
        if tag == 'equal':
            block = A[i1:i2]
            if len(block) > 4:
                rows.append(row('ctx', '', oi, ni, esc(block[0]))); oi += 1; ni += 1
                rows.append(row('ctx', '', '', '', f"… 未变动 {len(block)-2} 行 …"))
                oi += len(block) - 2; ni += len(block) - 2
                rows.append(row('ctx', '', oi, ni, esc(block[-1]))); oi += 1; ni += 1
            else:
                for txt in block:
                    rows.append(row('ctx', '', oi, ni, esc(txt))); oi += 1; ni += 1
        else:
            dels, adds = A[i1:i2], B[j1:j2]
            ndel += len(dels); nadd += len(adds)
            for k in range(max(len(dels), len(adds))):
                d = dels[k] if k < len(dels) else None
                a = adds[k] if k < len(adds) else None
                if d is not None and a is not None:
                    dh, ah = char_diff(d, a)
                    rows.append(row('del', '-', oi, None, dh)); oi += 1
                    rows.append(row('add', '+', None, ni, ah)); ni += 1
                elif d is not None:
                    rows.append(row('del', '-', oi, None, esc(d))); oi += 1
                else:
                    rows.append(row('add', '+', None, ni, esc(a))); ni += 1
    hunk = f"@@ -1,{len(A)} +1,{len(B)} @@ {esc(label)}"
    head = (f'<div class="fh"><span class="cmd">diff --git</span> a/{esc(label)} b/{esc(label)}\n'
            f'--- a/{esc(label)}（改前）\n+++ b/{esc(label)}（改后）</div>'
            f'<div class="hunk">{esc(hunk)}</div>')
    digits = len(str(max(len(A), len(B))))
    return f'<div class="file">{head}<div class="cb" style="--nw:{digits}ch">{"".join(rows)}</div></div>', ndel, nadd

def build(spec, out_path):
    tpl = (pathlib.Path(__file__).parent / "template.html").read_text()
    default_split = spec.get("split", "auto")
    hunks, td, ta = [], 0, 0
    for e in spec["entries"]:
        h, d, a = render_entry(e, default_split)
        hunks.append(h); td += d; ta += a
    summary = spec.get("summary") or f"共 {len(spec['entries'])} 条 · +{ta} 行 / -{td} 行"
    out = (tpl.replace("{{TITLE}}", esc(spec.get("title", "")))
              .replace("{{META}}", esc(spec.get("meta", "")))
              .replace("{{SUMMARY}}", summary)
              .replace("{{HUNKS}}", "".join(hunks))
              .replace("{{FOOT}}", esc(spec.get("foot", ""))))
    pathlib.Path(out_path).write_text(out)
    print("wrote", out_path, len(out))

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("spec", nargs="?")
    ap.add_argument("out", nargs="?")
    ap.add_argument("--before"); ap.add_argument("--after"); ap.add_argument("--out", dest="out_file")
    ap.add_argument("--title", default="文件对比 Diff"); ap.add_argument("--label", default="文件")
    ap.add_argument("--split", default="lines")
    args = ap.parse_args()
    if args.before and args.after:
        spec = {"title": args.title, "meta": f"{args.before} → {args.after}", "split": args.split,
                "foot": "通用 diff 模板 templates/diff-report/ 生成",
                "entries": [{"label": args.label,
                             "before": pathlib.Path(args.before).read_text(errors="ignore"),
                             "after": pathlib.Path(args.after).read_text(errors="ignore")}]}
        build(spec, args.out_file)
    else:
        spec = json.loads(pathlib.Path(args.spec).read_text())
        build(spec, args.out)

if __name__ == "__main__":
    main()
