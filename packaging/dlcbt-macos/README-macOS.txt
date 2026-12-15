DownLoadControlBT (DLCBT) for macOS, Apple Silicon (arm64)
Version VERSION_STAMP, built from source commit SOURCE_COMMIT
(the same source as the Linux x86_64 build VERSION_STAMP; same features).
Unofficial BiglyBT fork experiment; not an upstream BiglyBT release. For legal content only.

UNTESTED ON REAL MAC HARDWARE. It was assembled and statically checked on Linux.

Contents
  DownLoadControlBT.app   self-contained app (Temurin JRE JRE_VERSION aarch64 + SWT SWT_VERSION cocoa aarch64)
  LICENSE, version.txt, SOURCE.txt, PACKAGED-SHA256.txt, DownLoadControlBT-CHANGELOG.md

Opening it (the app is not notarized by Apple)
  1. Unzip, then drag DownLoadControlBT.app into /Applications.
  2. In Terminal, clear the download quarantine flag:
       xattr -dr com.apple.quarantine /Applications/DownLoadControlBT.app
  3. Double-click DownLoadControlBT.app.
  If macOS still says it cannot be opened: System Settings > Privacy & Security,
  scroll down, click "Open Anyway" for DownLoadControlBT, and confirm.

Where it keeps its data (separate from regular BiglyBT)
  ~/Library/Application Support/DownLoadControlBT/data/config      settings (biglybt.config)
  ~/Library/Application Support/DownLoadControlBT/data/downloads   default download folder
  ~/Library/Application Support/DownLoadControlBT/data/torrents    saved .torrent files
  ~/Library/Application Support/DownLoadControlBT/data/logs        biglybt.log, launcher.log
  It never uses ~/.biglybt or ~/Library/Application Support/BiglyBT (regular BiglyBT on macOS),
  and the launcher refuses to start if its config path resolves into either one.
  Nothing is written inside the .app bundle.

Same isolation settings as the Linux launcher: control port 26980 (not 6880), default
listen port 26981, platform manager and internal browser disabled, updates disabled.

Terminal options (optional)
  /Applications/DownLoadControlBT.app/Contents/MacOS/DownLoadControlBT --init-only
  DLCBT_CONSOLE=1 /Applications/DownLoadControlBT.app/Contents/MacOS/DownLoadControlBT   (log to terminal)
  DLCBT_COMPACT=1 ... adds -Dswt.autoScale=100 (Linux default; off on macOS)
Quit with DownLoadControlBT > Quit or File > Exit.
