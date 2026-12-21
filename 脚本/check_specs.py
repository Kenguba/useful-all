#!/usr/bin/env python3
"""
check_specs.py — 七仓文档与规范只读校验脚本（零外部依赖，Python 3 标准库）

适用：Kenguba 七仓（主源仓 useful-all）。
定版命名口径（2026-12-19 统一版）：
  - 规范/<主题>/README.md          通用正本（七仓逐字同步，查 SHA-256）
  - 规范/<主题>/stack_<技术栈>.md  技术栈共享正本（同层，禁建 stacks/ 目录；同栈仓逐字同步）
  - 规范/<主题>/diff_<主题>.md     本仓差异（永不跨仓覆盖同步；无实质差异不建，禁空壳）

用法：
  python3 check_specs.py --root <包含七仓的目录> [--json out.json] [--md out.md] [--strict]
"""

import argparse
import hashlib
import json
import os
import re
import urllib.parse
import subprocess
import sys
from collections import Counter, defaultdict

DEFAULT_REPOS = [
    "Anki-Android",
    "jpdict-android",
    "xyzt-fds-game",
    "xyzt-fds-game-backend",
    "jpcard-mix",
    "useful-all",
    "draft-test",
]
SOURCE_OF_TRUTH = "useful-all"

# 现行待改名为 stack_* 的共享文件名（批 1 前识别并报 NEEDS_RENAME_TO_STACK）
LEGACY_SHARED_DIFF_NAMES = {
    "diff_前端.md": "stack_前端.md",
    "diff_后端.md": "stack_后端.md",
    "diff_安卓.md": "stack_安卓.md",
}

# 须七仓逐字同步的科普/通用文档（5b 决定保留七仓全文，不单源化）
UNIVERSAL_DOCS = {
    "文档/Docker与Podman对照全表.md",
    "文档/公钥密码六件套-RSA-DH-ECDHE-ECDSA-ECIES-HPKE.md",
    "文档/图的类型与选用.md",
    "文档/埋点设计规范和模式.md",
    "文档/密码加密.md",
    "文档/网盘同步.md",
    "文档/安卓存储落位指南.md",
    "文档/安卓存储落位指南.html",
}

# 上游保护白名单（Anki-Android）
UPSTREAM_PROTECTED = {
    "Anki-Android": ["README.md", "AI_POLICY.md", "SECURITY.md", "CLAUDE.md", "docs/"],
}
STORAGE_ONLY_DIRS = {"useful-all": ["frontend/pages"]}
ROUTER_REQUIRED_COLS = ("索引词汇", "文件全名", "类别", "方向")
FORBIDDEN_ROUTER_TERMS = ("独立模块",)

# 扩展名 → 栈分类
STACK_EXTS = {
    "android": {".kt", ".java"},
    "web_frontend": {".vue", ".css", ".scss", ".html"},
    "js_ts": {".js", ".cjs", ".mjs", ".ts", ".tsx", ".jsx"},
    "unity_cs": {".cs"},
    "cpp": {".cpp", ".cc", ".cxx", ".h", ".hpp"},
    "dart_flutter": {".dart"},
    "rust": {".rs"},
    "python": {".py"},
    "sql": {".sql"},
    "shell": {".sh"},
    "jsd_3d": {".jsd"},
}

AGENTS_MAX_BYTES = 4096
SPEC_WARN_BYTES = 12288

MD_LINK_RE = re.compile(r"\]\(([^)#?\s]+)(?:[?#][^)]*)?\)")
BACKTICK_PATH_RE = re.compile(
    r"`((?:规范|文档|shareStyle|docs|模板|\.agents|h5|eg|mobile|hybrid-app|backend|frontend|脚本|测试)/[^`\s*<>]+(?:\.md|\.html|\.cjs|\.py|\.sh|\.csv)|(?:AGENTS|README|style)\.md)`"
)
SPEC_VER_RE = re.compile(r"spec-version[`\"'\s:]+(v[\d.]+)")
STUB_PHRASES = (
    "暂无具名差异条目",
    "暂无具名差异",
    "（待登记）",
    "待登记：",
    "（待补）",
)
POINTER_PHRASES = ("已融合进", "已搬位", "已归档", "已撤出", "本文件只留指针")
XREPO = ("cross-repo", "jpcard 仓", "竞速仓", "后端仓", "Kenguba/")


def git_ls_tree(repo_dir):
    out = subprocess.check_output(
        ["git", "-C", repo_dir, "-c", "core.quotepath=false", "ls-tree", "-r", "HEAD"]
    ).decode("utf-8", errors="replace")
    paths = {}
    for line in out.splitlines():
        meta, path = line.split("\t", 1)
        _, _, sha = meta.split()
        paths[path] = sha
    return paths


def git_working_tree(repo_dir):
    out = subprocess.check_output(["git", "-C", repo_dir, "-c", "core.quotepath=false", "ls-files", "--cached", "--others", "--exclude-standard"]).decode("utf-8", errors="replace")
    return {r: sha256_hex(open(os.path.join(repo_dir, r), "rb").read())[:12] for r in out.splitlines() if os.path.isfile(os.path.join(repo_dir, r))}


def git_head(repo_dir):
    return subprocess.check_output(
        ["git", "-C", repo_dir, "rev-parse", "HEAD"]
    ).decode("utf-8").strip()


def read_file_bytes(repo_dir, relpath, fetch_git=False):
    fp = os.path.join(repo_dir, relpath)
    if os.path.isfile(fp):
        with open(fp, "rb") as f:
            return f.read()
    if fetch_git:
        try:
            return subprocess.check_output(
                ["git", "-C", repo_dir, "show", f"HEAD:{relpath}"],
                stderr=subprocess.DEVNULL,
            )
        except subprocess.CalledProcessError:
            return None
    return None


def sha256_hex(data):
    return hashlib.sha256(data).hexdigest()


def is_stub_diff(text):
    """判定 diff_*.md 是否为空壳占位文件。"""
    stripped_lines = [l.strip() for l in text.splitlines() if l.strip()]
    if not stripped_lines:
        return True, "empty"
    raw_bytes = len(text.encode("utf-8"))
    has_stub_phrase = any(p in text for p in STUB_PHRASES)
    if not has_stub_phrase:
        return False, ""
    # 剔除标题、空表行、占位句后，看是否仍有实质条目
    substantive = []
    for l in stripped_lines:
        if l.startswith("#") or l.startswith("所属：") or l.startswith("|---") or l.startswith("| ---"):
            continue
        if any(p in l for p in STUB_PHRASES):
            continue
        if l in ("| 令牌 | 本仓登记值 | 备注 |", "|  |  |  |"):
            continue
        if "只记本仓与通用规范不同的取值" in l or "本仓差异路由器" in l or l.startswith("本仓差异(") or l.startswith("本仓差异：") or l.startswith("> -"):
            continue
        substantive.append(l)
    if len(substantive) == 0 and raw_bytes < 1200:
        return True, "placeholder"
    if "暂无具名差异条目" in text and raw_bytes < 500:
        return True, "placeholder"
    return False, ""


def is_pointer_file(text):
    return len(text.encode("utf-8")) < 500 and any(p in text for p in POINTER_PHRASES)


def detect_stacks(paths):
    counts = Counter()
    ext_counts = Counter()
    for p in paths:
        ext = os.path.splitext(p)[1].lower()
        if ext:
            ext_counts[ext] += 1
        for stack, exts in STACK_EXTS.items():
            if ext in exts:
                counts[stack] += 1
    return dict(counts), dict(ext_counts.most_common(15))


def scan_repo(repo_name, repo_dir, fetch_git=False, working_tree=False):
    head = git_head(repo_dir)
    tree = git_working_tree(repo_dir) if working_tree else git_ls_tree(repo_dir)
    all_paths = set(tree.keys())
    all_dirs = set()
    for p in all_paths:
        parts = p.split("/")
        for i in range(1, len(parts)):
            all_dirs.add("/".join(parts[:i]))
            all_dirs.add("/".join(parts[:i]) + "/")

    stack_counts, top_exts = detect_stacks(all_paths)
    md_paths = sorted(p for p in all_paths if p.lower().endswith(".md"))
    spec_paths = sorted(p for p in all_paths if p.startswith("规范/"))
    doc_paths = sorted(p for p in all_paths if p.startswith("文档/"))
    diff_paths = sorted(
        p for p in spec_paths if os.path.basename(p).startswith("diff_") and p.endswith(".md")
    )
    stack_file_paths = sorted(
        p for p in spec_paths if os.path.basename(p).startswith("stack_") and p.endswith(".md")
    )

    # 1. 禁止规范/<主题>/stacks/ 目录
    forbidden_stacks_dirs = sorted(
        d for d in all_dirs if re.match(r"^规范/[^/]+/stacks/?$", d)
    )

    # 2. 扫描关键 Markdown 文件：死链、体量、空壳 diff_、指针目录带 diff_、spec-version、孤儿
    scan_targets = sorted(
        p
        for p in all_paths
        if p.endswith(".md")
        and (
            p in ("AGENTS.md", "README.md", "仓根目录地图.md", "保留与删除清单.md")
            or p.startswith(("规范/", "文档/")) or p.endswith("/规范/README.md") or (p.count("/") == 1 and p.endswith("/README.md") and not p.startswith("模板/"))
        )
    )

    broken_links = []
    collateral_links = []
    stub_diffs = []
    real_diffs = []
    legacy_shared_diffs = []
    unfetched = []
    size_alerts = []
    pointer_dirs_with_diff = []
    referenced_in_scope = set()
    spec_versions = {}
    file_hashes = {}
    upstream_alerts = []

    # 预判重定向指针目录
    pointer_readmes = set()

    for rel in scan_targets:
        raw = read_file_bytes(repo_dir, rel, fetch_git=fetch_git)
        if raw is None:
            unfetched.append(rel)
            continue
        sz = len(raw)
        txt = raw.decode("utf-8", errors="replace")
        file_hashes[rel] = {"sha256": sha256_hex(raw), "git_sha1": tree[rel], "bytes": sz, "ptr": is_pointer_file(txt)}

        # 体量预算
        if rel == "AGENTS.md" and sz > AGENTS_MAX_BYTES:
            size_alerts.append({"path": rel, "bytes": sz, "limit": AGENTS_MAX_BYTES, "level": "FAIL"})
        elif rel.startswith("规范/") and sz > SPEC_WARN_BYTES:
            size_alerts.append({"path": rel, "bytes": sz, "limit": SPEC_WARN_BYTES, "level": "WARN"})

        # spec-version
        m_ver = SPEC_VER_RE.search(txt)
        if m_ver:
            spec_versions[rel] = m_ver.group(1)

        # 指针检测
        if rel.startswith("规范/") and os.path.basename(rel) == "README.md" and is_pointer_file(txt):
            pointer_readmes.add(os.path.dirname(rel))

        # diff_ 检测
        base = os.path.basename(rel)
        is_ptr = is_pointer_file(txt)
        if rel.startswith("规范/") and base.startswith("diff_") and not is_ptr:
            if base in LEGACY_SHARED_DIFF_NAMES:
                legacy_shared_diffs.append({"path": rel, "rename_to": LEGACY_SHARED_DIFF_NAMES[base], "bytes": sz})
            else:
                stub, reason = is_stub_diff(txt)
                if stub:
                    stub_diffs.append({"path": rel, "bytes": sz, "reason": reason})
                else:
                    real_diffs.append({"path": rel, "bytes": sz})

        # 死链与引用收集
        seen_in_file = set()
        is_arch = rel.startswith("文档/删除归档/")
        chk_col = ("/" in rel and "删除归档/" not in rel and not rel.startswith((".agents/skills/", "common/")) and "motion/packs/" not in rel)
        def _chk_col(k, p):
            if not chk_col or p.startswith("..") or p.lower().endswith((".png",".jpg",".jpeg",".gif",".webp",".svg")): return
            if not (p.endswith(".md") or "/规范" in p or "/docs" in p or p.startswith(("规范/","docs/","文档/")) or os.path.isdir(os.path.join(repo_dir, p))): return
            sd, td = [x for x in os.path.dirname(rel).split("/") if x], [x for x in os.path.dirname(p).split("/") if x]
            lp = lambda d: d[:-2] if len(d)>1 and d[-2]=="规范" else (d[:-1] if d and d[-1]=="规范" else d)
            sp, tp = lp(sd), lp(td)
            if td and not (sp==tp or tp[:len(sp)]==sp or sp[:len(tp)]==tp): collateral_links.append({"from": rel, "kind": k, "target": p})
        for m in MD_LINK_RE.finditer(txt):
            if is_arch: break
            target = m.group(1)
            if target.startswith(("http://", "https://", "mailto:", "file://")):
                continue
            resolved = os.path.normpath(os.path.join(os.path.dirname(rel), urllib.parse.unquote(target)))
            referenced_in_scope.add(resolved.rstrip("/"))
            _chk_col("mdlink", resolved.rstrip("/"))
            if resolved.startswith("../") or (resolved not in all_paths and resolved not in all_dirs and (resolved + "/") not in all_dirs):
                key = ("mdlink", target, resolved)
                if key not in seen_in_file:
                    seen_in_file.add(key)
                    broken_links.append({"from": rel, "kind": "mdlink", "target": target, "resolved": resolved})
        for m in BACKTICK_PATH_RE.finditer(txt):
            if is_arch or any(h in txt[max(0,m.start()-64):m.end()+16] for h in XREPO): continue
            target = m.group(1)
            if "<" in target or ">" in target:
                continue
            referenced_in_scope.add(target.rstrip("/"))
            _chk_col("tick", target.rstrip("/"))
            if target not in all_paths and target not in all_dirs and not (target.startswith("frontend/") and "game" in repo_name):
                # 排除指向仓根 README/AGENTS 被当做示例词的情形（如 `style.md` 若真不存在仍报）
                key = ("tick", target, target)
                if key not in seen_in_file:
                    seen_in_file.add(key)
                    broken_links.append({"from": rel, "kind": "tick", "target": target, "resolved": target})

        # Anki-Android 上游保护检查
        if repo_name == "Anki-Android" and rel == "README.md":
            for marker in ("路由表（头文件）", "网盘同步冲突口径", "规范/通用前端/README.md"):
                if marker in txt:
                    upstream_alerts.append({"path": rel, "marker": marker})

    # 指针目录仍带 diff_ 检查
    for pdir in sorted(pointer_readmes):
        for rel in diff_paths:
            if os.path.dirname(rel)==pdir and not is_pointer_file((read_file_bytes(repo_dir,rel) or b"").decode("utf-8","replace")):
                pointer_dirs_with_diff.append(rel)

    # 孤儿规范文件检查（仅检查 规范/<主题>/ 目录本身与子文件是否被引用）
    spec_dirs = sorted(set("/".join(p.split("/")[:2]) for p in spec_paths if len(p.split("/")) >= 3))
    orphan_dirs = []
    for sd in spec_dirs:
        if f"{sd}/README.md" not in referenced_in_scope and sd not in referenced_in_scope and not file_hashes.get(f"{sd}/README.md", {}).get("ptr"):
            orphan_dirs.append(sd)

    # 旧仓名 useful-budget 检查
    old_repo_refs = []
    for rel, meta in file_hashes.items():
        raw = read_file_bytes(repo_dir, rel, fetch_git=False)
        if raw and b"useful-budget" in raw:
            old_repo_refs.append(rel)

    # 也补录 UNIVERSAL_DOCS 中非 .md（如 .html）的哈希
    for rel in UNIVERSAL_DOCS:
        if rel in all_paths and rel not in file_hashes:
            raw = read_file_bytes(repo_dir, rel, fetch_git=fetch_git)
            if raw is not None:
                file_hashes[rel] = {"sha256": sha256_hex(raw), "git_sha1": tree[rel], "bytes": len(raw)}

    # 3. 根路由必有 + 存放层禁规范 + 子项目路由与向上锚点 + 双向同步
    missing_root_spec_router = [] if "规范/README.md" in all_paths else ["规范/README.md"]
    storage_dir_spec_violations = [
        f"{d}/规范/" for d in STORAGE_ONLY_DIRS.get(repo_name, [])
        if any(p.startswith(f"{d}/规范/") for p in all_paths)
    ]
    sub_spec_dirs = sorted(set(
        p.split("/规范/")[0] + "/规范" for p in all_paths
        if "/规范/" in p and not p.startswith(("规范/", "文档/删除归档/"))
    ))
    project_spec_router_issues, router_sync_issues = [], []

    def check_router(rrel, expected):
        raw = read_file_bytes(repo_dir, rrel, fetch_git=fetch_git)
        if not raw: return
        txt = raw.decode("utf-8", errors="replace")
        for c in ROUTER_REQUIRED_COLS:
            if c not in txt: router_sync_issues.append({"router": rrel, "issue": f"missing_col:{c}"})
        for bad in FORBIDDEN_ROUTER_TERMS:
            if bad in txt: project_spec_router_issues.append({"router": rrel, "issue": f"forbidden:{bad}"})
        links = [t for t in MD_LINK_RE.findall(txt) if not t.startswith(("http://", "https://", "mailto:", "file://"))]
        if not any(t.startswith("../") and (t.endswith("规范/README.md") or t.endswith("AGENTS.md")) for t in links):
            project_spec_router_issues.append({"router": rrel, "issue": "missing_upward_anchor"})
        rdir_rel = os.path.dirname(rrel)
        linked = {os.path.normpath(os.path.join(rdir_rel, t)).rstrip("/") for t in links}
        for exp in sorted(expected):
            if exp not in linked and os.path.basename(exp) not in txt:
                router_sync_issues.append({"router": rrel, "issue": f"unindexed:{exp}"})

    if "规范/README.md" in all_paths:
        check_router("规范/README.md", [f"{sd}/README.md" for sd in spec_dirs if f"{sd}/README.md" in all_paths and not file_hashes.get(f"{sd}/README.md", {}).get("ptr")])
    for sd in sub_spec_dirs:
        rf = f"{sd}/README.md"
        if rf not in all_paths: project_spec_router_issues.append({"router": sd, "issue": "missing_readme"})
        else: check_router(rf, [p for p in all_paths if os.path.dirname(p) == sd and p.endswith(".md") and p != rf])

    # 同样补录未在 scan_targets 中的 diff_ 或 stack_
    return {
        "repo": repo_name,
        "head": head,
        "head_short": head[:7],
        "total_files": len(all_paths),
        "md_count": len(md_paths),
        "spec_count": len(spec_paths),
        "doc_count": len(doc_paths),
        "diff_count": len(diff_paths),
        "stack_file_count": len(stack_file_paths),
        "stack_counts": stack_counts,
        "top_exts": top_exts,
        "forbidden_stacks_dirs": forbidden_stacks_dirs,
        "broken_links": broken_links,
        "stub_diffs": stub_diffs,
        "real_diffs": real_diffs,
        "legacy_shared_diffs": legacy_shared_diffs,
        "pointer_dirs_with_diff": pointer_dirs_with_diff,
        "orphan_dirs": orphan_dirs,
        "size_alerts": size_alerts,
        "old_repo_refs": old_repo_refs,
        "upstream_alerts": upstream_alerts,
        "missing_root_spec_router": missing_root_spec_router,
        "storage_dir_spec_violations": storage_dir_spec_violations,
        "project_spec_router_issues": project_spec_router_issues,
        "router_sync_issues": router_sync_issues,
        "collateral_links": collateral_links,
        "spec_versions": spec_versions,
        "unfetched": unfetched,
        "file_hashes": file_hashes,
        "spec_paths": spec_paths,
    }


def cross_repo_sync_check(results):
    """对比应逐字一致的 README.md / stack_*.md / UNIVERSAL_DOCS。"""
    sync_targets = defaultdict(dict)  # relpath -> {repo: sha256}
    for r in results:
        name = r["repo"]
        for rel, meta in r["file_hashes"].items():
            base = os.path.basename(rel)
            is_universal_spec = rel.startswith("规范/") and rel != "规范/README.md" and not base.startswith("diff_")
            is_legacy_stack = rel.startswith("规范/") and base in LEGACY_SHARED_DIFF_NAMES
            is_universal_doc = rel in UNIVERSAL_DOCS or rel == "AGENTS.md"
            if (is_universal_spec or is_legacy_stack or is_universal_doc) and not meta.get("ptr"):
                sync_targets[rel][name] = meta["sha256"]

    drifts = []
    synced = []
    for rel, repo_shas in sorted(sync_targets.items()):
        if len(repo_shas) < 2:
            continue
        groups = defaultdict(list)
        for rn, sh in repo_shas.items():
            groups[sh[:12]].append(rn)
        if len(groups) > 1:
            drifts.append({
                "path": rel,
                "present_in": len(repo_shas),
                "versions": len(groups),
                "sot_sha": repo_shas.get(SOURCE_OF_TRUTH, "")[:12] or "(absent)",
                "groups": {k: sorted(v) for k, v in groups.items()},
            })
        else:
            synced.append({"path": rel, "present_in": len(repo_shas), "sha": next(iter(groups.keys()))})
    return drifts, synced


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--root", required=True, help="包含七仓目录的父目录")
    ap.add_argument("--repos", nargs="*", default=DEFAULT_REPOS)
    ap.add_argument("--fetch-git", action="store_true", help="本地未检出时经 git show 读取 HEAD blob")
    ap.add_argument("--working-tree", action="store_true", help="扫描工作区而非 HEAD")
    ap.add_argument("--json", help="输出 JSON 路径")
    ap.add_argument("--strict", action="store_true", help="发现任一 ERROR 项时返回非零退出码")
    args = ap.parse_args()

    results = []
    for r in args.repos:
        rdir = os.path.join(args.root, r)
        if not os.path.isdir(os.path.join(rdir, ".git")):
            print(f"[SKIP] {r}: not a git repo at {rdir}", file=sys.stderr)
            continue
        results.append(scan_repo(r, rdir, fetch_git=args.fetch_git, working_tree=args.working_tree))

    drifts, synced = cross_repo_sync_check(results)

    totals = {
        "total_files": sum(r["total_files"] for r in results),
        "md_count": sum(r["md_count"] for r in results),
        "spec_count": sum(r["spec_count"] for r in results),
        "doc_count": sum(r["doc_count"] for r in results),
        "diff_count": sum(r["diff_count"] for r in results),
        "stack_file_count": sum(r["stack_file_count"] for r in results),
        "stub_diffs": sum(len(r["stub_diffs"]) for r in results),
        "real_diffs": sum(len(r["real_diffs"]) for r in results),
        "legacy_shared_diffs": sum(len(r["legacy_shared_diffs"]) for r in results),
        "broken_links": sum(len(r["broken_links"]) for r in results),
        "forbidden_stacks_dirs": sum(len(r["forbidden_stacks_dirs"]) for r in results),
        "pointer_dirs_with_diff": sum(len(r["pointer_dirs_with_diff"]) for r in results),
        "orphan_dirs": sum(len(r["orphan_dirs"]) for r in results),
        "old_repo_refs": sum(len(r["old_repo_refs"]) for r in results),
        "upstream_alerts": sum(len(r["upstream_alerts"]) for r in results),
        "missing_root_spec_router": sum(len(r["missing_root_spec_router"]) for r in results),
        "storage_dir_spec_violations": sum(len(r["storage_dir_spec_violations"]) for r in results),
        "project_spec_router_issues": sum(len(r["project_spec_router_issues"]) for r in results),
        "router_sync_issues": sum(len(r["router_sync_issues"]) for r in results),
        "collateral_links": sum(len(r["collateral_links"]) for r in results),
        "unfetched": sum(len(r["unfetched"]) for r in results),
        "drifts": len(drifts),
        "synced": len(synced),
    }

    print("=== CHECK_SPECS SUMMARY ===")
    for r in results:
        print(
            f"  {r['repo']:22s} {r['head_short']} files={r['total_files']:4d} md={r['md_count']:3d} "
            f"规范={r['spec_count']:2d} 文档={r['doc_count']:2d} diff_={r['diff_count']:2d} "
            f"(stub={len(r['stub_diffs'])}, real={len(r['real_diffs'])}, legacy_shared={len(r['legacy_shared_diffs'])}) "
            f"broken={len(r['broken_links'])} orphan={len(r['orphan_dirs'])} unfetched={len(r['unfetched'])}"
        )
    print("TOTALS:", json.dumps(totals, ensure_ascii=False))
    print(f"DRIFTS ({len(drifts)}):")
    for d in drifts:
        print(f"  [{d['present_in']}/7, {d['versions']}v] {d['path']} -> {d['groups']}")

    if args.json:
        with open(args.json, "w", encoding="utf-8") as f:
            json.dump({"totals": totals, "drifts": drifts, "synced": synced, "repos": results}, f, ensure_ascii=False, indent=2)

    error_count = (
        totals["broken_links"]
        + totals["forbidden_stacks_dirs"]
        + totals["stub_diffs"]
        + totals["pointer_dirs_with_diff"]
        + totals["drifts"]
        + totals["upstream_alerts"]
        + totals["legacy_shared_diffs"]
        + totals["missing_root_spec_router"]
        + totals["storage_dir_spec_violations"]
        + totals["project_spec_router_issues"]
        + totals["router_sync_issues"]
        + totals["collateral_links"]
    )
    if args.strict and error_count > 0:
        sys.exit(1)


if __name__ == "__main__":
    main()
