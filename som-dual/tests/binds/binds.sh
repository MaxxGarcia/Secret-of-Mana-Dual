#!/bin/bash
# CONTROLLER BUTTONS (0.45): MainActivity.Binds, cut out of the app's own source, on the PC's JVM, with small stand-ins
# for Android's SparseIntArray and KeyEvent. The SELECT key clears a row; every other key binds. Under a second.
HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="$(cd "$HERE/../.." && pwd)"
SRC="$ROOT/app/src/com/jack/somdual"
OUT=$(mktemp -d)
python3 "$HERE/extract_binds.py" "$SRC/MainActivity.java" "$OUT/Binds.java" || exit 1
javac -nowarn -encoding UTF-8 -d "$OUT" "$HERE/shims/android/util/SparseIntArray.java" "$HERE/shims/android/view/KeyEvent.java" \
  "$SRC/Sfc.java" "$SRC/Native.java" "$OUT/Binds.java" "$HERE/BindsTest.java" || exit 1
java -cp "$OUT" com.jack.somdual.BindsTest; r=$?
rm -rf "$OUT"
exit $r
