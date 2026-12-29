#!/usr/bin/env python3
from pathlib import Path
import sys,zipfile,wave,math,struct
base=Path(sys.argv[1]).resolve()
settings=next(base.rglob("settings.gradle.kts"),None)
if not settings: raise SystemExit("Không tìm thấy settings.gradle.kts")
root=settings.parent
engine=root/"app/src/main/assets/engine"; engine.mkdir(parents=True,exist_ok=True)
found=False
for apk_path in (Path.cwd()/"duckchess-live.apk",Path.cwd()/"duckchess-live.zip"):
 if not apk_path.exists(): continue
 try:
  with zipfile.ZipFile(apk_path) as apk:
   names=apk.namelist()
   for leaf in ("stockfish.js","stockfish.wasm","stockfish.wasm.js"):
    matches=[n for n in names if n.endswith("/assets/engine/"+leaf) or n=="assets/engine/"+leaf]
    if matches: (engine/leaf).write_bytes(apk.read(matches[0]))
   found=all((engine/n).is_file() for n in ("stockfish.js","stockfish.wasm","stockfish.wasm.js"))
   if found: break
 except zipfile.BadZipFile: pass
if not found: raise SystemExit("Không tìm thấy bộ Stockfish WASM trong APK DuckChess của repository.")
(root/"app/src/main/assets/stockfish-arm64").unlink(missing_ok=True)
(root/"app/src/main/java/com/ghuychess/app/StockfishRunner.kt").unlink(missing_ok=True)

main=root/"app/src/main/java/com/ghuychess/app/MainActivity.kt"; s=main.read_text()
s=s.replace("import android.app.Activity\n","import android.app.Activity\nimport android.media.MediaPlayer\nimport android.graphics.Canvas\nimport android.graphics.Paint\nimport android.graphics.RectF\nimport android.animation.ValueAnimator\nimport android.view.animation.LinearInterpolator\n")
s=s.replace("    private lateinit var pageProgress: ProgressBar\n","    private lateinit var pageProgress: ProgressBar\n    private var chillPlayer: MediaPlayer? = null\n    private var chillPlaying = false\n")
s=s.replace("""    private val bg = Color.rgb(9, 11, 17)
    private val panel = Color.rgb(19, 22, 31)
    private val panel2 = Color.rgb(29, 33, 45)
    private val red = Color.rgb(244, 55, 83)
    private val muted = Color.rgb(158, 166, 184)
""","""    private val bg = Color.rgb(255, 246, 249)
    private val panel = Color.rgb(255, 255, 255)
    private val panel2 = Color.rgb(255, 235, 242)
    private val red = Color.rgb(211, 91, 132)
    private val muted = Color.rgb(145, 105, 124)
    private val ink = Color.rgb(76, 49, 63)
""")
s=s.replace("        root = FrameLayout(this).apply { setBackgroundColor(bg) }\n","""        root = FrameLayout(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(255, 247, 250), Color.rgb(255, 239, 246), Color.rgb(248, 240, 255)))
        }
""")
s=s.replace("        root.addView(web, FrameLayout.LayoutParams(-1, -1))\n","        root.addView(web, FrameLayout.LayoutParams(-1, -1))\n        root.addView(SakuraPetalView(this), FrameLayout.LayoutParams(-1, -1))\n")
for a,b in [
("background = rounded(panel, 0xEE13161F.toInt(), 18)","background = rounded(0x66FFFFFF, 0xDFFFFFFF.toInt(), 18)"),
("background = rounded(panel, 0xEE13161F.toInt(), 16)","background = rounded(0x66FFFFFF, 0xDFFFFFFF.toInt(), 16)"),
("background = rounded(panel, 0xF51A1E29.toInt(), 22)","background = rounded(0x77FFFFFF, 0xEFFFFFFF.toInt(), 22)"),
("background = rounded(panel2, 0xFF252A38.toInt(), 13)","background = rounded(0x88E7AFC4.toInt(), 0xDFFFFFFF.toInt(), 13)"),
("background = rounded(panel2, 0xFF252A38.toInt(), 11)","background = rounded(0x88E7AFC4.toInt(), 0xDFFFFFFF.toInt(), 11)"),
('text = "PRACTICE EDITION  •  WEB"','text = "SAKURA  •  LIQUID GLASS  •  CHILL"'),
("setTextColor(Color.WHITE); textSize = 17f;","setTextColor(ink); textSize = 17f;"),
("setTextColor(Color.WHITE); textSize = 9f;","setTextColor(muted); textSize = 9f;"),
('addNavButton(navBar, "⋯", "Công cụ") { toggleMenu() }','addNavButton(navBar, "♫", "Nhạc Chill") { toggleMusic() }\n        addNavButton(navBar, "⋯", "Công cụ") { toggleMenu() }'),
('addMenuButton("♟   Stockfish • Phân tích offline", null)','addMenuButton("♟   Stockfish WASM • Phân tích offline", null)'),
('setTextColor(Color.WHITE); gravity = Gravity.CENTER_VERTICAL','setTextColor(ink); gravity = Gravity.CENTER_VERTICAL'),
('textSize = 21f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE)','textSize = 21f; typeface = Typeface.DEFAULT_BOLD; setTextColor(ink)')]:
 s=s.replace(a,b)
s=s.replace('        addMenuButton("♟   Stockfish WASM • Phân tích offline", null) { startActivity(android.content.Intent(this, AnalysisActivity::class.java)); toggleMenu(false) }','        addMenuButton("♟   Stockfish WASM • Phân tích offline", null) { startActivity(android.content.Intent(this, AnalysisActivity::class.java)); toggleMenu(false) }\n        addMenuButton("♫   Nhạc Chill: bật / tắt", null) { toggleMusic() }')
s=s.replace('        val message = "WebView Chess.com/Lichess: Đã tích hợp\\n" +','        val message = "Giao diện Sakura Liquid Glass: Đã tích hợp\\n" +\n            "Cánh hoa anh đào: Đã tích hợp\\n" +\n            "Nhạc Chill offline: Đã tích hợp\\n" +\n            "WebView Chess.com/Lichess: Đã tích hợp\\n" +')
s=s.replace('            "Stockfish ARM64: Đã đóng gói, cần kiểm thử trên máy Android ARM64 API 29+\\n" +','            "Stockfish WASM offline: Đã tích hợp\\n" +')
s=s.replace("    private fun rounded(stroke: Int, fill: Int, radius: Int) = GradientDrawable().apply {","""    private fun toggleMusic() {
        try {
            if (chillPlayer == null) chillPlayer = MediaPlayer.create(this, R.raw.sakura_chill)?.apply { isLooping = true }
            val player = chillPlayer
            if (player == null) { Toast.makeText(this, "Không tải được nhạc Chill", Toast.LENGTH_SHORT).show(); return }
            if (chillPlaying) { player.pause(); chillPlaying = false; Toast.makeText(this, "Đã tạm dừng nhạc", Toast.LENGTH_SHORT).show() }
            else { player.start(); chillPlaying = true; Toast.makeText(this, "Đang phát Sakura Chill", Toast.LENGTH_SHORT).show() }
        } catch (e: Exception) { Toast.makeText(this, "Lỗi phát nhạc: " + e.message, Toast.LENGTH_LONG).show() }
    }
    private fun rounded(stroke: Int, fill: Int, radius: Int) = GradientDrawable().apply {""")
s=s.replace("        if (::web.isInitialized) { web.stopLoading(); web.destroy() }\n        super.onDestroy()","        if (::web.isInitialized) { web.stopLoading(); web.destroy() }\n        chillPlayer?.release(); chillPlayer = null; chillPlaying = false\n        super.onDestroy()")
if "class SakuraPetalView" not in s:
 s+="""

private class SakuraPetalView(context: android.content.Context) : View(context) {
 private data class Petal(var x:Float,var y:Float,var size:Float,var speed:Float,var sway:Float,var phase:Float,var alpha:Int)
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG); private val petals=ArrayList<Petal>(); private var phase=0f
 private val animator=ValueAnimator.ofFloat(0f,1f).apply { duration=16000L; repeatCount=ValueAnimator.INFINITE; interpolator=LinearInterpolator(); addUpdateListener { tick(); invalidate() } }
 init { isClickable=false; isFocusable=false; val r=java.util.Random(27); repeat(28){petals.add(Petal(r.nextFloat(),r.nextFloat(),5f+r.nextFloat()*8f,.0007f+r.nextFloat()*.0013f,.012f+r.nextFloat()*.018f,r.nextFloat()*6.28f,95+r.nextInt(90)))}; animator.start() }
 private fun tick(){phase+=.035f;for(p in petals){p.y+=p.speed*2.5f;p.x+=kotlin.math.sin(phase+p.phase)*p.sway*.012f;if(p.y>1.08f){p.y=-.06f;p.x=(p.x+.37f)%1f};if(p.x<-.05f)p.x=1.05f else if(p.x>1.05f)p.x=-.05f}}
 override fun onDraw(c:Canvas){super.onDraw(c);val w=width.toFloat();val h=height.toFloat();for(p in petals){c.save();c.translate(p.x*w,p.y*h);c.rotate((phase*24f+p.phase*57f)%360f);paint.color=Color.argb(p.alpha,244,157,188);c.drawOval(RectF(-p.size*.55f,-p.size,p.size*.55f,p.size),paint);paint.color=Color.argb(p.alpha/2,255,224,235);c.drawOval(RectF(-p.size*.22f,-p.size*.72f,p.size*.22f,p.size*.72f),paint);c.restore()}}
 override fun onDetachedFromWindow(){animator.cancel();super.onDetachedFromWindow()}
}
"""
main.write_text(s)

analysis="""package com.ghuychess.app
import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream
class AnalysisActivity:Activity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=Color.rgb(255,246,249);window.navigationBarColor=Color.rgb(255,246,249)
 val web=WebView(this);web.setBackgroundColor(Color.rgb(255,246,249));web.settings.javaScriptEnabled=true;web.settings.domStorageEnabled=true;web.settings.allowFileAccess=false;web.settings.allowContentAccess=false
 web.webViewClient=object:WebViewClient(){
 override fun shouldOverrideUrlLoading(view:WebView,request:WebResourceRequest)=request.url.host!="ghuychess.local"
 override fun shouldInterceptRequest(view:WebView,request:WebResourceRequest):WebResourceResponse?{val u=request.url;if(u.host!="ghuychess.local")return empty();val p=u.path.orEmpty().removePrefix("/")
 val a=when(p){ "","analysis.html"->"engine/analysis.html";"stockfish.wasm.js"->"engine/stockfish.wasm.js";"stockfish.wasm"->"engine/stockfish.wasm";"stockfish.js"->"engine/stockfish.js";else->return empty()}
 return try{val m=when{a.endsWith(".html")->"text/html";a.endsWith(".wasm")->"application/wasm";else->"application/javascript"};WebResourceResponse(m,"UTF-8",assets.open(a))}catch(_:Exception){empty()}}
 };setContentView(web);web.loadUrl("https://ghuychess.local/analysis.html")}
 private fun empty()=WebResourceResponse("text/plain","UTF-8",ByteArrayInputStream(ByteArray(0)))
}
"""
(root/"app/src/main/java/com/ghuychess/app/AnalysisActivity.kt").write_text(analysis)
html="""<!doctype html><html lang="vi"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Sakura Stockfish</title><style>
:root{color-scheme:light;--pink:#d35b84;--ink:#55394a;--muted:#98778a}*{box-sizing:border-box}body{margin:0;padding:22px;background:linear-gradient(145deg,#fff7fa,#f8eff8);font:15px system-ui;color:var(--ink);min-height:100vh}.card{background:#ffffffbd;border:1px solid #e8b7ca99;border-radius:24px;padding:20px;box-shadow:0 14px 38px #c77b9b22;backdrop-filter:blur(18px)}h1{font-size:20px;margin:0 0 7px;color:var(--pink)}p{color:var(--muted);line-height:1.5;font-size:13px}textarea,input{width:100%;border:1px solid #e6bfd0;border-radius:14px;background:#fff9fc;padding:12px;color:var(--ink);font:13px monospace;margin:8px 0}textarea{min-height:94px;resize:vertical}.row{display:flex;gap:9px}.row>*{flex:1}button{border:0;border-radius:14px;padding:13px 10px;background:linear-gradient(135deg,#ed9ab7,#cf5b88);color:white;font-weight:700;margin:5px 0}button.secondary{background:#fff;border:1px solid #e8b7ca;color:var(--pink)}#output{white-space:pre-wrap;overflow-wrap:anywhere;background:#fff9fc;border:1px solid #efd3df;border-radius:14px;padding:12px;min-height:170px;max-height:42vh;overflow:auto;font:12px ui-monospace,monospace;color:#624658}#status{font-weight:700;color:var(--pink)}
</style></head><body><main class="card"><h1>🌸 SAKURA • STOCKFISH WASM</h1><p>Phân tích offline cho luyện tập riêng hoặc xem lại ván đã kết thúc.</p><div id="status">Đang khởi động engine…</div><label>FEN</label><textarea id="fen">rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1</textarea><label>Độ sâu</label><input id="depth" type="number" min="1" max="24" value="12"><div class="row"><button id="go">PHÂN TÍCH</button><button id="stop" class="secondary">DỪNG</button></div><pre id="output">Stockfish WASM đang nạp…</pre><button class="secondary" onclick="history.back()">QUAY LẠI</button></main><script>
const out=document.getElementById('output'),status=document.getElementById('status');let worker=null,ready=false,thinking=false;function log(s){out.textContent+=s+'\\\\n';out.scrollTop=out.scrollHeight}function boot(){try{worker=new Worker('/stockfish.wasm.js');worker.onmessage=e=>{const line=String(e.data||'');if(line==='uciok'){ready=true;status.textContent='● WASM SẴN SÀNG • OFFLINE'}log(line);if(line.startsWith('bestmove ')){thinking=false;status.textContent='Phân tích hoàn tất 🌸'}};worker.onerror=e=>{status.textContent='Lỗi WASM: '+(e.message||'không khởi động được');log(status.textContent)};worker.postMessage('uci')}catch(e){status.textContent='Không khởi động được WASM: '+e.message}}document.getElementById('go').onclick=()=>{if(!ready){log('Engine chưa sẵn sàng.');return}const fen=document.getElementById('fen').value.trim();if(fen.split(/\\\\s+/).length!==6){log('FEN cần đủ 6 trường.');return}const depth=Math.max(1,Math.min(24,Number(document.getElementById('depth').value)||12));out.textContent='';thinking=true;status.textContent='Đang phân tích…';worker.postMessage('ucinewgame');worker.postMessage('isready');worker.postMessage('position fen '+fen);worker.postMessage('go depth '+depth)};document.getElementById('stop').onclick=()=>{if(worker&&thinking){worker.postMessage('stop');status.textContent='Đã gửi lệnh dừng'}};boot();
</script></body></html>"""
(engine/"analysis.html").write_text(html)

raw=root/"app/src/main/res/raw";raw.mkdir(parents=True,exist_ok=True);sr=22050;seconds=18
chords=[(146.83,185,220,277.18),(123.47,146.83,185,220),(98,123.47,146.83,185),(110,138.59,164.81,220)]
with wave.open(str(raw/"sakura_chill.wav"),"wb") as w:
 w.setnchannels(1);w.setsampwidth(2);w.setframerate(sr);frames=bytearray()
 for i in range(sr*seconds):
  t=i/sr;ch=chords[int(t//4.5)%4];fade=min(1,t/1.5,(seconds-t)/1.5);v=0
  for j,f in enumerate(ch):v+=(.105/(j+1))*math.sin(2*math.pi*f*t+.1*math.sin(2*math.pi*.12*t+j))+(.025/(j+1))*math.sin(2*math.pi*f*2.01*t)
  v*=max(0,fade)*(.82+.18*math.sin(2*math.pi*.07*t));frames+=struct.pack("<h",int(max(-1,min(1,v))*.72*32767))
 w.writeframes(frames)
g=root/"app/build.gradle.kts";gs=g.read_text().replace("versionCode = 6","versionCode = 7").replace('versionName = "1.5"','versionName = "1.6-sakura"')
if "compileOptions {" not in gs:gs=gs.replace("android {",'android {\\n compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }\\n kotlinOptions { jvmTarget = "17" }')
g.write_text(gs)
(root/"README.md").write_text("# GHuyChess Android v1.6 Sakura • Liquid Glass • Stockfish WASM\\n\\n- Sakura hồng phấn, Liquid Glass trong suốt và cánh hoa rơi.\\n- Nhạc Chill nguyên bản phát lặp offline, có nút bật/tắt.\\n- Stockfish WASM từ APK DuckChess của repository, chạy offline.\\n- Giữ WebView Chess.com/Lichess, menu nổi, dấu trang, lịch sử và hồ sơ.\\n\\nStockfish GPLv3; giữ giấy phép và thông tin bản quyền. Engine dành cho luyện tập riêng hoặc xem lại ván đã kết thúc. Build bằng Android Studio, SDK 35 và JDK 17.\\n")
print(root)
