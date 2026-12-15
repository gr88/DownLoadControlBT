#!/usr/bin/env python3
# make-zip.py SRC_DIR OUT.zip : zip SRC_DIR (as its top folder) keeping Unix modes
# and symlinks (create_system=3), so Finder Archive Utility, ditto -x -k and unzip
# restore executable bits.
import os, stat, sys, zipfile
src = os.path.abspath(sys.argv[1]); out = sys.argv[2]
base = os.path.dirname(src)
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
    top = os.path.relpath(src, base)
    zi = zipfile.ZipInfo(top + "/"); zi.create_system = 3
    zi.external_attr = ((stat.S_IFDIR | 0o755) << 16) | 0x10
    z.writestr(zi, b"")
    for root, dirs, files in os.walk(src, followlinks=False):
        dirs.sort(); files.sort()
        entries = [(d, True) for d in dirs] + [(f, False) for f in files]
        for name, is_dir in entries:
            full = os.path.join(root, name); rel = os.path.relpath(full, base)
            st = os.lstat(full)
            if stat.S_ISLNK(st.st_mode):
                zi = zipfile.ZipInfo(rel); zi.create_system = 3
                zi.external_attr = (stat.S_IFLNK | 0o755) << 16
                z.writestr(zi, os.readlink(full))
            elif is_dir:
                zi = zipfile.ZipInfo(rel + "/"); zi.create_system = 3
                zi.external_attr = ((stat.S_IFDIR | 0o755) << 16) | 0x10
                z.writestr(zi, b"")
            else:
                zi = zipfile.ZipInfo.from_file(full, rel); zi.create_system = 3
                zi.external_attr = (stat.S_IFREG | stat.S_IMODE(st.st_mode)) << 16
                zi.compress_type = zipfile.ZIP_DEFLATED
                with open(full, "rb") as fh: z.writestr(zi, fh.read())
