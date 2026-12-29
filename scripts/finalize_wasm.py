#!/usr/bin/env python3
from pathlib import Path
import sys
root=Path(sys.argv[1])
engine=root/"app/src/main/assets/engine"
(engine/"stockfish.js").unlink(missing_ok=True)
activity=root/"app/src/main/java/com/ghuychess/app/AnalysisActivity.kt"
s=activity.read_text().replace(';"stockfish.js"->"engine/stockfish.js"','')
activity.write_text(s)
html=engine/"analysis.html"
s=html.read_text()
s=s.replace(r"\\\\n",r"\n").replace(r"\\\\s+",r"\s+")
html.write_text(s)
# Fix newline escapes in the generated Gradle Kotlin DSL and README.
gradle=root/"app/build.gradle.kts"
s=gradle.read_text().replace(r"\n", "\n")
gradle.write_text(s)
readme=root/"README.md"
s=readme.read_text().replace(r"\n", "\n")
readme.write_text(s)
print("WASM-only payload and Gradle files ready")
