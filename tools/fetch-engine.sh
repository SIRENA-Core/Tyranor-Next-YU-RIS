#!/usr/bin/env bash
# 从 yuris-kernel 的本地构建或 GitHub Release 填充宿主 jniLibs。
#
# 用法：
#   tools/fetch-engine.sh ../yuris-kernel          # 本地内核检出（默认）
#   tools/fetch-engine.sh --release v0.5.5         # 从内核 Release 下载
#   tools/fetch-engine.sh --release latest         # 最新 Release
#
# 产物落到 app/src/main/jniLibs/<abi>/{libyu_host_android.so,libc++_shared.so}；
# .so 已在 .gitignore 中，不随宿主仓库提交。v0.6.1 起 Serica 静态链入宿主 so，
# 旧产物中的 libserica.so 会在取库时清理。

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
LOCK="$ROOT/engine/source-lock.json"
TARGET="$ROOT/app/src/main/jniLibs"
TMP_DIR=""
REPO="NotFaceGUI/yuris-kernel"
ABIS=("arm64-v8a" "x86_64")

usage() {
    sed -n '2,12p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'
    exit "${1:-0}"
}

sha256_of() {
    if command -v sha256sum >/dev/null 2>&1; then
        sha256sum "$1" | awk '{print $1}'
    else
        shasum -a 256 "$1" | awk '{print $1}'
    fi
}

copy_abi() {
    local src_dir="$1" abi="$2" so cxx serica
    so="$(find "$src_dir" -type f -path "*/$abi/libyu_host_android.so" -print -quit)"
    cxx="$(find "$src_dir" -type f -path "*/$abi/libc++_shared.so" -print -quit)"
    serica="$(find "$src_dir" -type f -path "*/$abi/libserica.so" -print -quit)"
    if [[ -z "$so" ]]; then
        echo "错误：$src_dir 下找不到 $abi/libyu_host_android.so" >&2
        return 1
    fi
    mkdir -p "$TARGET/$abi"
    cp -f "$so" "$TARGET/$abi/libyu_host_android.so"
    if [[ -n "$serica" ]]; then
        cp -f "$serica" "$TARGET/$abi/libserica.so"
    else
        rm -f "$TARGET/$abi/libserica.so"
        if grep -aq 'libserica\.so' "$TARGET/$abi/libyu_host_android.so"; then
            echo "错误：$abi/libyu_host_android.so 依赖 libserica.so，但 $src_dir 中找不到该库" >&2
            return 1
        fi
    fi
    if [[ -n "$cxx" ]]; then
        cp -f "$cxx" "$TARGET/$abi/libc++_shared.so"
    else
        echo "提示：未找到 $abi/libc++_shared.so（由系统或内核依赖提供时可不带）"
    fi
    echo "  $abi/libyu_host_android.so  sha256=$(sha256_of "$TARGET/$abi/libyu_host_android.so")"
    if [[ -n "$serica" ]]; then
        echo "  $abi/libserica.so  sha256=$(sha256_of "$TARGET/$abi/libserica.so")"
    fi
}

fetch_local() {
    local src="${1:-$ROOT/../yuris-kernel}"
    src="$(cd "$src" 2>/dev/null && pwd)" || {
        echo "错误：找不到内核检出：${1:-$ROOT/../yuris-kernel}" >&2
        exit 2
    }
    local jni="$src/android/app/src/main/jniLibs"
    if [[ ! -d "$jni" ]]; then
        echo "错误：$jni 不存在；先在内核仓库执行 tools/android/build.sh。" >&2
        exit 2
    fi
    echo "从本地内核检出复制：$src"
    for abi in "${ABIS[@]}"; do
        copy_abi "$jni" "$abi"
    done
}

fetch_release() {
    local tag="${1:-}"
    [[ -n "$tag" ]] || {
        echo "错误：--release 需要标签，例如 --release v0.5.5" >&2
        exit 2
    }
    if [[ "$tag" != "latest" && "$tag" != v* ]]; then
        tag="v$tag"
    fi

    TMP_DIR="$(mktemp -d)"
    trap 'rm -rf "$TMP_DIR"' EXIT

    if ! command -v gh >/dev/null 2>&1; then
        echo "错误：需要 GitHub CLI（gh）下载 Release 资产。" >&2
        exit 2
    fi

    local pattern="*-android-so.zip"
    echo "下载 $REPO $tag 的 $pattern ..."
    gh release download "$tag" -R "$REPO" -p "$pattern" -D "$TMP_DIR"

    local zip
    zip="$(find "$TMP_DIR" -maxdepth 1 -name '*-android-so.zip' -print -quit)"
    [[ -n "$zip" ]] || {
        echo "错误：Release 里没有 android-so.zip。" >&2
        exit 3
    }

    local expected=""
    local py=""
    # Windows 上 `python3` 常指向 Microsoft Store 占位 stub：`command -v` 能找到，
    # 执行却直接失败（退出码 49）。先实际跑一次，挑真正可用的解释器。
    if command -v python3 >/dev/null 2>&1 && python3 -I -c 'import sys' >/dev/null 2>&1; then
        py="python3"
    elif command -v python >/dev/null 2>&1 && python -I -c 'import sys' >/dev/null 2>&1; then
        py="python"
    fi
    if [[ -n "$py" ]]; then
        # 校验是可选项：解释器或 source-lock 读取失败时只跳过比对，不中断取引擎。
        expected="$("$py" -I - "$LOCK" "$(basename "$zip")" <<'PY' || true
import json, sys
with open(sys.argv[1], encoding="utf-8") as fh:
    lock = json.load(fh)
artifact = lock.get("artifact", {})
if artifact.get("releaseAsset") == sys.argv[2]:
    print(artifact.get("releaseAssetSha256", ""))
PY
)"
    fi
    local actual
    actual="$(sha256_of "$zip")"
    if [[ -n "$expected" && "$expected" != "$actual" ]]; then
        echo "错误：下载产物 SHA-256 与 source-lock.json 不一致" >&2
        echo "  期望 $expected" >&2
        echo "  实际 $actual" >&2
        exit 4
    fi
    echo "  $(basename "$zip")  sha256=$actual"

    local unpack="$TMP_DIR/unpacked"
    mkdir -p "$unpack"
    unzip -q "$zip" -d "$unpack"
    for abi in "${ABIS[@]}"; do
        copy_abi "$unpack" "$abi"
    done
}

MODE="local"
ARG=""
case "${1:-}" in
    -h|--help)
        usage 0
        ;;
    --release)
        MODE="release"
        ARG="${2:-}"
        ;;
    "")
        ;;
    -*)
        echo "未知参数：$1" >&2
        usage 2
        ;;
    *)
        ARG="$1"
        ;;
esac

if [[ "$MODE" == "release" ]]; then
    fetch_release "$ARG"
else
    fetch_local "$ARG"
fi

echo "完成：$TARGET"
