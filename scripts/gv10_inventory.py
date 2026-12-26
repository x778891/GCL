#!/usr/bin/env python3
"""GCL GV1.0 界面存量统计（门禁 G1/G2 用）。

用法：python3 scripts/gv10_inventory.py [仓库根]
输出：旧界面包文件/行数、旧布局存量、新界面规模、单元测试与仪器测试数量。
只读，不改任何文件。
"""
import os
import re
import sys
import collections

LEGACY_PKGS = ("account", "controller", "download", "manage", "multiplayer", "setting", "version", "main")
LEGACY_MARKERS = tuple(f"/ui/{p}/" for p in LEGACY_PKGS)


def read(p):
    return open(p, encoding="utf-8", errors="ignore").read()


def main():
    repo = sys.argv[1] if len(sys.argv) > 1 else "."
    src = os.path.join(repo, "FCL/src/main/java")
    ldir = os.path.join(repo, "FCL/src/main/res/layout")

    # 1) 旧界面包规模
    legacy_files, legacy_lines = 0, 0
    for p in LEGACY_PKGS:
        d = os.path.join(src, "com/tungsten/fcl/ui", p)
        if not os.path.isdir(d):
            continue
        for dp, _, fs in os.walk(d):
            for f in fs:
                legacy_files += 1
                legacy_lines += len(read(os.path.join(dp, f)).splitlines())

    # 2) 新界面包规模
    gclui = os.path.join(src, "com/tungsten/fcl/gclui")
    gcl_files = gcl_lines = 0
    for dp, _, fs in os.walk(gclui):
        for f in fs:
            gcl_files += 1
            gcl_lines += len(read(os.path.join(dp, f)).splitlines())

    # 3) 布局归属（R.layout + ViewBinding + XML include 闭包）
    layouts = {x[:-4] for x in os.listdir(ldir) if x.endswith(".xml")}

    def bind(name):
        return "".join(w.capitalize() for w in name.split("_")) + "Binding"

    inc = collections.defaultdict(set)
    for l in layouts:
        s = read(os.path.join(ldir, l + ".xml"))
        for m in re.finditer(r"@layout/([a-z0-9_]+)", s):
            if m.group(1) in layouts:
                inc[l].add(m.group(1))

    refs = collections.defaultdict(set)
    for dp, _, fs in os.walk(src):
        for f in fs:
            if not f.endswith((".kt", ".java")):
                continue
            p = os.path.join(dp, f)
            s = read(p)
            for m in re.finditer(r"R\.layout\.([a-z0-9_]+)", s):
                refs[m.group(1)].add(p)
            for l in layouts:
                if re.search(r"\b" + bind(l) + r"\b", s):
                    refs[l].add(p)

    def is_legacy(p):
        return any(m in p for m in LEGACY_MARKERS)

    def closure(roots):
        seen, st = set(roots), list(roots)
        while st:
            x = st.pop()
            for y in inc[x]:
                if y not in seen:
                    seen.add(y)
                    st.append(y)
        return seen

    legacy_roots = {l for l, ps in refs.items() if ps and all(is_legacy(p) for p in ps)}
    keep_roots = {l for l, ps in refs.items() if ps and not any(is_legacy(p) for p in ps)}
    legacy_l = closure(legacy_roots)
    keep_l = closure(keep_roots)
    orphan = layouts - legacy_l - keep_l

    # 4) 测试数量
    def count_tests(d):
        n = 0
        for dp, _, fs in os.walk(os.path.join(repo, d)):
            for f in fs:
                if f.endswith((".kt", ".java")):
                    n += len(re.findall(r"@Test\b", read(os.path.join(dp, f))))
        return n

    print("== GCL GV1.0 界面存量统计 ==")
    print(f"旧界面包: {legacy_files} 文件 / {legacy_lines} 行")
    print(f"新界面包 gclui: {gcl_files} 文件 / {gcl_lines} 行")
    print(f"布局 XML 总数: {len(layouts)}")
    print(f"  旧界面专属(含 include 闭包): {len(legacy_l)}")
    print(f"  非旧界面(保留): {len(keep_l)}")
    print(f"  无引用(待核): {len(orphan)} -> {', '.join(sorted(orphan))}")
    print(f"JVM 单测 @Test: {count_tests('FCL/src/test')}")
    print(f"仪器测试 androidTest @Test: {count_tests('FCL/src/androidTest')}")

    # G2 门禁判定（GV1.0：旧界面专属布局清零；白名单在 docs/GV1.0-界面清点表.md）
    if len(legacy_l) == 0:
        print("G2 布局判定: PASS (旧界面专属布局 0)")
    else:
        print(f"G2 布局判定: NOT YET (旧界面专属布局 {len(legacy_l)}，目标 0)")


if __name__ == "__main__":
    main()