#!/usr/bin/env bash
# Assemble DownLoadControlBT-macos-arm64-<stamp>.zip on Linux from:
#   LINUX_PKG   extracted Linux release dir of the same build (BiglyBT.jar, commons-cli.jar,
#               tools/InitIsolatedConfig.class, LICENSE, CHANGELOG are platform-neutral and reused)
#   JRE_TGZ     Temurin aarch64 macOS JRE tar.gz (official Adoptium download)
#   SWT_JAR     org.eclipse.swt.cocoa.macosx.aarch64 jar matching the Linux SWT (3.129.0 = 4968r13)
# Env: DLCBT_VERSION_STAMP (required), DLCBT_OUTDIR, DLCBT_STAGE.
set -euo pipefail
SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd -P)
SRC_ROOT=$(cd "$SCRIPT_DIR/../.." && pwd -P)
LINUX_PKG=$(cd "$1" && pwd -P); JRE_TGZ=$(readlink -f "$2"); SWT_JAR=$(readlink -f "$3")
STAMP="${DLCBT_VERSION_STAMP:?set DLCBT_VERSION_STAMP}"
OUTDIR="${DLCBT_OUTDIR:-$SRC_ROOT/../artifacts}"
STAGE="${DLCBT_STAGE:-$SCRIPT_DIR/stage}"
NAME="DownLoadControlBT-macos-arm64-${STAMP}"
TOP="$STAGE/$NAME"; APP="$TOP/DownLoadControlBT.app"; C="$APP/Contents"; RES="$C/Resources/app"

[[ "$(cat "$LINUX_PKG/version.txt")" == "$STAMP" ]] || { echo "ERROR: Linux package version != $STAMP" >&2; exit 1; }
SOURCE_COMMIT=$(sed -n 's/^source_commit=//p' "$LINUX_PKG/SOURCE.txt")
PKG_COMMIT=$(git -C "$SRC_ROOT" rev-parse HEAD)
[[ -z "$(git -C "$SRC_ROOT" status --porcelain -- packaging/dlcbt-macos)" ]] || { echo "ERROR: packaging/dlcbt-macos is dirty" >&2; exit 1; }
SWT_VER=$(unzip -p "$SWT_JAR" META-INF/MANIFEST.MF | tr -d '\r' | sed -n 's/^Bundle-Version: //p')
SWT_LIBVER=$(unzip -p "$SWT_JAR" version.txt | tr -d '\r\n')

rm -rf "$STAGE"; mkdir -p "$C/MacOS" "$RES/tools" "$RES/swtlib" "$C/PlugIns" "$OUTDIR"

install -m 644 "$LINUX_PKG/BiglyBT.jar" "$RES/BiglyBT.jar"
install -m 644 "$LINUX_PKG/commons-cli.jar" "$RES/commons-cli.jar"
install -m 644 "$LINUX_PKG/tools/InitIsolatedConfig.class" "$RES/tools/InitIsolatedConfig.class"
install -m 644 "$SWT_JAR" "$RES/swt.jar"
(cd "$RES/swtlib" && unzip -q "$SWT_JAR" 'libswt-*.jnilib' && chmod 644 ./*.jnilib)
install -m 755 "$SCRIPT_DIR/DownLoadControlBT" "$C/MacOS/DownLoadControlBT"
sed "s/VERSION_STAMP/${STAMP}/g" "$SCRIPT_DIR/Info.plist.in" > "$C/Info.plist"; chmod 644 "$C/Info.plist"
printf 'APPL????' > "$C/PkgInfo"
python3 "$SCRIPT_DIR/make-icns.py" "$SRC_ROOT/assets/linux/biglybt.png" "$C/Resources/DownLoadControlBT.icns"

# Temurin JRE bundle copied unmodified so its vendor signatures and seal stay intact.
JTMP=$(mktemp -d); tar xzf "$JRE_TGZ" -C "$JTMP"
JDIR=$(find "$JTMP" -mindepth 1 -maxdepth 1 -type d | head -n 1)
mv "$JDIR" "$C/PlugIns/jre.jre"; rm -rf "$JTMP"
JRE_VER=$(sed -n 's/^JAVA_RUNTIME_VERSION="\(.*\)"/\1/p' "$C/PlugIns/jre.jre/Contents/Home/release")

cat > "$TOP/SOURCE.txt" <<EOF
source_commit=$SOURCE_COMMIT
packaging_commit=$PKG_COMMIT
upstream_version=4.1.0.1_B07
upstream_repo=https://github.com/BiglySoftware/BiglyBT
fork=https://github.com/gr88/DownLoadControlBT
branch=DownLoadControlBT
pull_request=https://github.com/gr88/DownLoadControlBT/pull/1
package_version=$STAMP
package_version_zone=America/Chicago
architecture=macos-arm64
biglybt_jar=reused byte-for-byte from DownLoadControlBT-linux-x86_64-$STAMP (platform-neutral Java bytecode)
swt=org.eclipse.platform:org.eclipse.swt.cocoa.macosx.aarch64:$SWT_VER ($SWT_LIBVER, same SWT as the Linux build) renamed to swt.jar
jre=Eclipse Temurin $JRE_VER aarch64 macOS JRE (Adoptium), Contents/PlugIns/jre.jre
main_class=com.biglybt.ui.Main
launcher=packaging/dlcbt-macos/DownLoadControlBT
EOF
printf '%s\n' "$STAMP" > "$TOP/version.txt"
install -m 644 "$LINUX_PKG/LICENSE" "$TOP/LICENSE"
install -m 644 "$LINUX_PKG/DownLoadControlBT-CHANGELOG.md" "$TOP/DownLoadControlBT-CHANGELOG.md"
sed "s/VERSION_STAMP/${STAMP}/g; s/SOURCE_COMMIT/${SOURCE_COMMIT}/g; s/JRE_VERSION/${JRE_VER}/g; s/SWT_VERSION/${SWT_LIBVER} (${SWT_VER})/g" "$SCRIPT_DIR/README-macOS.txt" > "$TOP/README-macOS.txt"
for f in LICENSE version.txt SOURCE.txt; do install -m 644 "$TOP/$f" "$RES/$f"; done

{
  echo "packaged_files_sha256:"
  (cd "$TOP" && find . -path ./DownLoadControlBT.app/Contents/PlugIns -prune -o -type f ! -name PACKAGED-SHA256.txt -print | sed 's|^\./||' | LC_ALL=C sort | xargs -d '\n' sha256sum)
  echo "jre_tarball_sha256: $(sha256sum "$JRE_TGZ" | cut -d' ' -f1)  $(basename "$JRE_TGZ")"
} > "$TOP/PACKAGED-SHA256.txt"

if find "$TOP" \( -name '*.torrent' -o -name 'biglybt.config' -o -name '*.log' -o -name '.git' -o -name 'hosts.yml' \) -print -quit | grep -q .; then
  echo "ERROR: unexpected sensitive file staged" >&2; exit 1
fi

rm -f "$OUTDIR/$NAME.zip"
python3 "$SCRIPT_DIR/make-zip.py" "$TOP" "$OUTDIR/$NAME.zip"
(cd "$OUTDIR" && sha256sum "$NAME.zip" > "$NAME.zip.sha256")
echo "Wrote $OUTDIR/$NAME.zip"; cat "$OUTDIR/$NAME.zip.sha256"
