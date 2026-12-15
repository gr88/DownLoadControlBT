#!/usr/bin/env python3
# make-icns.py SRC.png OUT.icns : PNG-based .icns (ic07 128px, ic08 256px)
import io, struct, sys
from PIL import Image
src = Image.open(sys.argv[1]).convert("RGBA")
chunks = b""
for typ, size in ((b"ic07", 128), (b"ic08", 256)):
    buf = io.BytesIO()
    src.resize((size, size), Image.LANCZOS).save(buf, format="PNG")
    data = buf.getvalue()
    chunks += typ + struct.pack(">I", len(data) + 8) + data
open(sys.argv[2], "wb").write(b"icns" + struct.pack(">I", len(chunks) + 8) + chunks)
