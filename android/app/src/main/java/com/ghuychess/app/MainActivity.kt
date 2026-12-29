package com.ghuychess.app

import android.app.Activity
import android.media.MediaPlayer
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.animation.ValueAnimator
import android.view.animation.LinearInterpolator
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class MainActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var web: WebView
    private lateinit var menu: LinearLayout
    private lateinit var fab: TextView
    private lateinit var topBar: LinearLayout
    private lateinit var pageProgress: ProgressBar
    private var chillPlayer: MediaPlayer? = null
    private var chillPlaying = false
    private var menuVisible = false
    private val bg = Color.rgb(255, 246, 249)
    private val panel = Color.rgb(255, 255, 255)
    private val panel2 = Color.rgb(255, 235, 242)
    private val red = Color.rgb(211, 91, 132)
    private val muted = Color.rgb(145, 105, 124)
    private val ink = Color.rgb(76, 49, 63)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
        buildUi()
    }

    private fun buildUi() {
        root = FrameLayout(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(255, 247, 250), Color.rgb(255, 239, 246), Color.rgb(248, 240, 255)))
        }
        web = WebView(this).apply {
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    val host = uri.host.orEmpty().lowercase()
                    val allowed = host == "chess.com" || host.endsWith(".chess.com") || host == "lichess.org" || host.endsWith(".lichess.org")
                    if (allowed) return false
                    Toast.makeText(this@MainActivity, "Liên kết ngoài đã bị chặn", Toast.LENGTH_SHORT).show()
                    return true
                }
                override fun onPageFinished(view: WebView, url: String) {
                    addHistory(url, view.title ?: url)
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    if (::pageProgress.isInitialized) {
                        pageProgress.progress = newProgress
                        pageProgress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
                    }
                    if (::topBar.isInitialized && view != null) {
                        val titleView = (topBar.getChildAt(0) as? LinearLayout)?.getChildAt(1) as? TextView
                        titleView?.text = (view.title ?: "CHESS PRACTICE").take(34)
                    }
                }
            }
            loadUrl("https://www.chess.com/play/computer")
        }
        root.addView(web, FrameLayout.LayoutParams(-1, -1))
        root.addView(SakuraPetalView(this), FrameLayout.LayoutParams(-1, -1))
        pageProgress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(red)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(panel2)
            visibility = View.GONE
        }
        root.addView(pageProgress, FrameLayout.LayoutParams(-1, dp(3), Gravity.TOP).apply {
            topMargin = dp(72); leftMargin = dp(12); rightMargin = dp(12)
        })

        topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(9), dp(16), dp(9))
            background = rounded(0x66FFFFFF, 0xDFFFFFFF.toInt(), 18)
            elevation = dp(8).toFloat()
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(TextView(this).apply {
            text = "GHUYCHESS"
            setTextColor(ink); textSize = 17f; typeface = Typeface.DEFAULT_BOLD
            letterSpacing = .12f
        })
        brand.addView(TextView(this).apply {
            text = "SAKURA  •  LIQUID GLASS  •  CHILL"
            setTextColor(muted); textSize = 9f; letterSpacing = .12f
        })
        topBar.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        topBar.addView(TextView(this).apply {
            text = "●  READY"
            setTextColor(Color.rgb(104, 220, 157)); textSize = 10f; typeface = Typeface.DEFAULT_BOLD
        })
        root.addView(topBar, FrameLayout.LayoutParams(-1, dp(58), Gravity.TOP).apply {
            leftMargin = dp(12); rightMargin = dp(12); topMargin = dp(12)
        })

        val navBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(4), dp(6), dp(4))
            background = rounded(0x66FFFFFF, 0xDFFFFFFF.toInt(), 16)
            elevation = dp(6).toFloat()
        }
        addNavButton(navBar, "‹", "Quay lại") { if (web.canGoBack()) web.goBack() }
        addNavButton(navBar, "›", "Tiến tới") { if (web.canGoForward()) web.goForward() }
        addNavButton(navBar, "↻", "Tải lại") { web.reload() }
        addNavButton(navBar, "⌂", "Trang chủ") { web.loadUrl("https://www.chess.com/") }
        addNavButton(navBar, "♫", "Nhạc Chill") { toggleMusic() }
        addNavButton(navBar, "⋯", "Công cụ") { toggleMenu() }
        root.addView(navBar, FrameLayout.LayoutParams(-1, dp(44), Gravity.TOP).apply {
            leftMargin = dp(12); rightMargin = dp(12); topMargin = dp(76)
        })

        menu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = rounded(0x77FFFFFF, 0xEFFFFFFF.toInt(), 22)
            elevation = dp(22).toFloat()
            visibility = View.GONE
        }
        menu.addView(TextView(this).apply {
            text = "COMMAND CENTER"
            setTextColor(red); textSize = 11f; typeface = Typeface.DEFAULT_BOLD
            letterSpacing = .14f; setPadding(dp(4), dp(2), 0, dp(10))
        })
        addMenuButton("⌂   Trang chủ", "https://www.chess.com/")
        addMenuButton("♟   Chơi với máy", "https://www.chess.com/play/computer")
        addMenuButton("▤   Games", "https://www.chess.com/games")
        addMenuButton("✦   Puzzles", "https://www.chess.com/puzzles")
        addMenuButton("♞   Lichess", "https://lichess.org/")
        addMenuButton("⚔   Thử thách bạn bè", "https://www.chess.com/play/online/friend")
        addMenuButton("⌕   Mở địa chỉ / tìm kiếm", null) { showAddressDialog() }
        addMenuButton("▣   Thêm dấu trang", null) { saveCurrentPage() }
        addMenuButton("★   Quản lý dấu trang", null) { showBookmarks() }
        addMenuButton("◷   Lịch sử truy cập", null) { showHistory() }
        addMenuButton("⌗   Sao chép liên kết", null) { copyCurrentUrl() }
        addMenuButton("♙   Hồ sơ người chơi", null) { showPlayerProfile() }
        addMenuButton("♟   Stockfish WASM • Phân tích offline", null) { startActivity(android.content.Intent(this, AnalysisActivity::class.java)); toggleMenu(false) }
        addMenuButton("♫   Nhạc Chill: bật / tắt", null) { toggleMusic() }
        addMenuButton("⌕   Kiểm tra FEN", null) { showFenDialog() }
        addMenuButton("⚙   Cài đặt WebView", null) { showSettingsDialog() }
        addMenuButton("ⓘ   Kiểm tra thành phần", null) { showComponentStatus() }
        addMenuButton("↗   Chia sẻ liên kết", null) { shareCurrentPage() }
        addMenuButton("Ẩn bảng điều khiển", null) { toggleMenu(false) }
        root.addView(menu, FrameLayout.LayoutParams(dp(258), -2, Gravity.TOP or Gravity.END).apply {
            topMargin = dp(126); rightMargin = dp(12)
        })

        fab = TextView(this).apply {
            text = "GH"
            textSize = 17f; typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(0xFFFF526B.toInt(), 0xFFB90F36.toInt())).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), 0x66FFFFFF)
            }
            elevation = dp(20).toFloat()
            contentDescription = "Mở menu GHuyChess"
        }
        val fabLp = FrameLayout.LayoutParams(dp(58), dp(58), Gravity.END or Gravity.CENTER_VERTICAL).apply { rightMargin = dp(14) }
        root.addView(fab, fabLp)
        enableDrag(fab)
        setContentView(root)
        restoreFabPosition()
    }

    private fun addMenuButton(label: String, url: String?, action: (() -> Unit)? = null) {
        val b = TextView(this).apply {
            text = label; textSize = 14f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(ink); gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), 0, dp(10), 0)
            background = rounded(0x88E7AFC4.toInt(), 0xDFFFFFFF.toInt(), 13)
            isClickable = true; isFocusable = true
            setOnClickListener {
                when {
                    action != null -> action()
                    url != null -> { web.loadUrl(url); toggleMenu(false) }
                    else -> showFenDialog()
                }
            }
        }
        menu.addView(b, LinearLayout.LayoutParams(-1, dp(45)).apply { bottomMargin = dp(7) })
    }

    private fun showAddressDialog() {
        val input = EditText(this).apply {
            hint = "https://www.chess.com/ hoặc từ khóa tìm kiếm"
            setTextColor(Color.WHITE); setHintTextColor(muted)
            setSingleLine(true)
            setText(web.url.orEmpty())
        }
        AlertDialog.Builder(this).setTitle("Mở trang hoặc tìm kiếm").setView(input)
            .setPositiveButton("Mở") { _, _ ->
                val raw = input.text.toString().trim()
                if (raw.isNotEmpty()) {
                    val target = if (raw.contains(".") && !raw.contains(" ")) {
                        if (raw.startsWith("http://") || raw.startsWith("https://")) raw else "https://$raw"
                    } else "https://www.google.com/search?q=" + android.net.Uri.encode(raw)
                    val uri = android.net.Uri.parse(target)
                    val host = uri.host.orEmpty().lowercase()
                    if (host == "chess.com" || host.endsWith(".chess.com") || host == "lichess.org" || host.endsWith(".lichess.org")) web.loadUrl(target)
                    else Toast.makeText(this, "Chỉ mở Chess.com và Lichess trong bản này", Toast.LENGTH_LONG).show()
                }
                toggleMenu(false)
            }.setNegativeButton("Hủy", null).show()
    }

    private fun saveCurrentPage() {
        val url = web.url ?: return
        val prefs = getSharedPreferences("ghuychess", MODE_PRIVATE)
        val entries = prefs.getStringSet("bookmarks", emptySet())?.toMutableSet() ?: mutableSetOf()
        entries.add("$url|||${web.title ?: url}")
        prefs.edit().putStringSet("bookmarks", entries).apply()
        Toast.makeText(this, "Đã thêm dấu trang", Toast.LENGTH_SHORT).show()
        toggleMenu(false)
    }

    private fun showBookmarks() {
        val prefs = getSharedPreferences("ghuychess", MODE_PRIVATE)
        val entries = prefs.getStringSet("bookmarks", emptySet())?.toList()?.sorted() ?: emptyList()
        if (entries.isEmpty()) {
            Toast.makeText(this, "Chưa có dấu trang", Toast.LENGTH_SHORT).show()
            return
        }
        val labels = entries.map { it.substringAfter("|||", it).take(55) }.toTypedArray()
        AlertDialog.Builder(this).setTitle("DẤU TRANG")
            .setItems(labels) { _, which ->
                val url = entries[which].substringBefore("|||")
                if (isAllowedUrl(url)) web.loadUrl(url)
                toggleMenu(false)
            }
            .setNeutralButton("Xóa tất cả") { _, _ ->
                prefs.edit().remove("bookmarks").apply()
                Toast.makeText(this, "Đã xóa dấu trang", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Đóng", null).show()
        toggleMenu(false)
    }

    private fun addHistory(url: String, title: String) {
        if (!isAllowedUrl(url)) return
        val prefs = getSharedPreferences("ghuychess", MODE_PRIVATE)
        val items = prefs.getStringSet("history", emptySet())?.toMutableSet() ?: mutableSetOf()
        items.remove("$url|||$title")
        items.add("$url|||$title")
        prefs.edit().putStringSet("history", items).apply()
    }

    private fun showHistory() {
        val items = getSharedPreferences("ghuychess", MODE_PRIVATE)
            .getStringSet("history", emptySet())?.toList()?.sortedDescending() ?: emptyList()
        if (items.isEmpty()) {
            Toast.makeText(this, "Lịch sử đang trống", Toast.LENGTH_SHORT).show()
            return
        }
        val labels = items.takeLast(40).reversed().map { it.substringAfter("|||", it).take(55) }.toTypedArray()
        val urls = items.takeLast(40).reversed()
        AlertDialog.Builder(this).setTitle("LỊCH SỬ GẦN ĐÂY")
            .setItems(labels) { _, which ->
                val url = urls[which].substringBefore("|||")
                if (isAllowedUrl(url)) web.loadUrl(url)
                toggleMenu(false)
            }
            .setNeutralButton("Xóa lịch sử") { _, _ ->
                getSharedPreferences("ghuychess", MODE_PRIVATE).edit().remove("history").apply()
                Toast.makeText(this, "Đã xóa lịch sử", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Đóng", null).show()
        toggleMenu(false)
    }

    private fun copyCurrentUrl() {
        val url = web.url ?: return
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("GHuyChess URL", url))
        Toast.makeText(this, "Đã sao chép liên kết", Toast.LENGTH_SHORT).show()
        toggleMenu(false)
    }

    private fun isAllowedUrl(value: String): Boolean {
        val uri = android.net.Uri.parse(value)
        val host = uri.host.orEmpty().lowercase()
        return uri.scheme == "https" &&
            (host == "chess.com" || host.endsWith(".chess.com") ||
             host == "lichess.org" || host.endsWith(".lichess.org"))
    }

    private fun shareCurrentPage() {
        val url = web.url ?: return
        val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"; putExtra(android.content.Intent.EXTRA_TEXT, url)
        }
        startActivity(android.content.Intent.createChooser(send, "Chia sẻ trang cờ vua"))
        toggleMenu(false)
    }

    private fun showSettingsDialog() {
        val options = arrayOf("Giao diện máy tính", "Giao diện di động", "Phóng to 110%", "Cỡ chữ mặc định", "Xóa bộ nhớ đệm WebView")
        AlertDialog.Builder(this).setTitle("Cài đặt trình duyệt")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> { web.settings.userAgentString = web.settings.userAgentString.replace(" Mobile", ""); web.reload() }
                    1 -> { web.settings.userAgentString = android.webkit.WebSettings.getDefaultUserAgent(this); web.reload() }
                    2 -> web.settings.textZoom = 110
                    3 -> web.settings.textZoom = 100
                    4 -> { web.clearCache(true); web.clearHistory(); Toast.makeText(this, "Đã xóa cache và lịch sử WebView", Toast.LENGTH_SHORT).show() }
                }
                toggleMenu(false)
            }.setNegativeButton("Đóng", null).show()
    }

    private fun addNavButton(parent: LinearLayout, label: String, description: String, action: () -> Unit) {
        val item = TextView(this).apply {
            text = label; contentDescription = description; gravity = Gravity.CENTER
            textSize = 21f; typeface = Typeface.DEFAULT_BOLD; setTextColor(ink)
            background = rounded(0x88E7AFC4.toInt(), 0xDFFFFFFF.toInt(), 11)
            setOnClickListener { action() }
        }
        parent.addView(item, LinearLayout.LayoutParams(0, dp(36), 1f).apply { leftMargin = dp(3); rightMargin = dp(3) })
    }

    private fun isValidFen(fen: String): Boolean {
        val f = fen.trim().split(Regex("\\s+"))
        if (f.size != 6 || f[1] !in listOf("w", "b") || !f[2].matches(Regex("(KQ?k?q?|Q?k?q?|k?q?|-)"))) return false
        val ranks = f[0].split("/")
        if (ranks.size != 8) return false
        for (rank in ranks) {
            var squares = 0
            for (c in rank) {
                if (c in '1'..'8') squares += c.digitToInt()
                else if (c in "prnbqkPRNBQK") squares++ else return false
            }
            if (squares != 8) return false
        }
        if (!f[3].matches(Regex("-|[a-h][36]"))) return false
        if (f[4].toIntOrNull()?.let { it >= 0 } != true || f[5].toIntOrNull()?.let { it >= 1 } != true) return false
        return f[0].count { it == 'K' } == 1 && f[0].count { it == 'k' } == 1
    }

    private fun showFenDialog() {
        val input = EditText(this).apply {
            hint = "Dán FEN của vị thế luyện tập hoặc ván đã kết thúc"
            setTextColor(Color.WHITE); setHintTextColor(muted)
            setSingleLine(false); minLines = 2
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(12), dp(20), 0)
            addView(TextView(this@MainActivity).apply {
                text = "PHÂN TÍCH VỊ THẾ RIÊNG"
                setTextColor(red); textSize = 16f; typeface = Typeface.DEFAULT_BOLD
            })
            addView(TextView(this@MainActivity).apply {
                text = "Màn hình phân tích Stockfish nằm trong menu chính. Chỉ dùng cho luyện tập riêng hoặc xem lại ván đã kết thúc."
                setTextColor(muted); textSize = 12f; setPadding(0, dp(8), 0, dp(4))
            })
            addView(input)
        }
        AlertDialog.Builder(this)
            .setView(container)
            .setPositiveButton("Kiểm tra") { _, _ ->
                val valid = isValidFen(input.text.toString())
                Toast.makeText(this, if (valid) "FEN có cấu trúc cơ bản hợp lệ." else "FEN chưa đúng định dạng 6 trường.", Toast.LENGTH_LONG).show()
            }
            .setNegativeButton("Đóng", null)
            .show()
        toggleMenu(false)
    }

    private fun toggleMenu(show: Boolean = !menuVisible) {
        menuVisible = show
        menu.visibility = if (show) View.VISIBLE else View.GONE
        menu.animate().alpha(if (show) 1f else 0f).setDuration(140).start()
    }

    private fun enableDrag(view: View) {
        var downX = 0f; var downY = 0f; var moved = false
        view.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> { downX = event.rawX; downY = event.rawY; moved = false; true }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downX; val dy = event.rawY - downY
                    if (abs(dx) > dp(4) || abs(dy) > dp(4)) moved = true
                    if (moved) {
                        val lp = v.layoutParams as FrameLayout.LayoutParams
                        lp.gravity = Gravity.TOP or Gravity.START
                        lp.leftMargin = (lp.leftMargin + dx).toInt().coerceIn(0, (root.width - v.width).coerceAtLeast(0))
                        lp.topMargin = (lp.topMargin + dy).toInt().coerceIn(0, (root.height - v.height).coerceAtLeast(0))
                        lp.rightMargin = 0; lp.bottomMargin = 0
                        v.layoutParams = lp
                        downX = event.rawX; downY = event.rawY
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (moved) saveFabPosition() else toggleMenu()
                    true
                }
                else -> false
            }
        }
    }

    private fun showPlayerProfile() {
        val prefs = getSharedPreferences("ghuychess", MODE_PRIVATE)
        val name = EditText(this).apply {
            hint = "Tên người chơi"
            setTextColor(Color.WHITE); setHintTextColor(muted)
            setText(prefs.getString("player_name", "Gia Huy"))
            setSingleLine(true)
        }
        val info = TextView(this).apply {
            text = "THỐNG KÊ TRÊN THIẾT BỊ\n\nThắng: ${prefs.getInt("wins", 0)}     Hòa: ${prefs.getInt("draws", 0)}     Thua: ${prefs.getInt("losses", 0)}\nTổng ván: ${prefs.getInt("wins", 0) + prefs.getInt("draws", 0) + prefs.getInt("losses", 0)}\nELO: Chưa xếp hạng\n\nLưu ý: thống kê chỉ cập nhật khi GHuyChess có dữ liệu kết quả đáng tin cậy; hiện chưa tự đọc kết quả trận trên website."
            setTextColor(muted); textSize = 13f; setPadding(0, dp(10), 0, 0)
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(10), dp(22), 0)
            addView(TextView(this@MainActivity).apply {
                text = "HỒ SƠ NGƯỜI CHƠI"; setTextColor(red); textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
            })
            addView(name)
            addView(info)
        }
        AlertDialog.Builder(this).setTitle("GHuyChess • Hồ sơ")
            .setView(box)
            .setPositiveButton("Lưu") { _, _ ->
                val value = name.text.toString().trim().ifBlank { "Gia Huy" }
                prefs.edit().putString("player_name", value).apply()
                Toast.makeText(this, "Đã lưu hồ sơ", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Đóng", null).show()
        toggleMenu(false)
    }

    private fun showComponentStatus() {
        val message = "Giao diện Sakura Liquid Glass: Đã tích hợp\n" +
            "Cánh hoa anh đào: Đã tích hợp\n" +
            "Nhạc Chill offline: Đã tích hợp\n" +
            "WebView Chess.com/Lichess: Đã tích hợp\n" +
            "Dấu trang và lịch sử: Đã tích hợp\n" +
            "Lưu vị trí icon nổi: Đã tích hợp trong bản này\n" +
            "Hồ sơ cơ bản: Đã tích hợp\n" +
            "Bàn cờ chơi chính: Chess.com trong WebView\n" +
            "Stockfish WASM offline: Đã tích hợp\n" +
            "Phân tích FEN offline: Đã thêm màn hình UCI\n" +
            "Tự nhận diện kết quả và chơi lại: Chưa tích hợp"
        AlertDialog.Builder(this).setTitle("KIỂM TRA THÀNH PHẦN")
            .setMessage(message).setPositiveButton("Đóng", null).show()
        toggleMenu(false)
    }

    private fun restoreFabPosition() {
        fab.post {
            val prefs = getSharedPreferences("ghuychess", MODE_PRIVATE)
            val nx = prefs.getFloat("fab_x_norm", 1f).coerceIn(0f, 1f)
            val ny = prefs.getFloat("fab_y_norm", 0.5f).coerceIn(0f, 1f)
            val maxX = (root.width - fab.width).coerceAtLeast(0)
            val maxY = (root.height - fab.height).coerceAtLeast(0)
            val lp = fab.layoutParams as FrameLayout.LayoutParams
            lp.gravity = Gravity.TOP or Gravity.START
            lp.leftMargin = (nx * maxX).toInt()
            lp.topMargin = (ny * maxY).toInt()
            lp.rightMargin = 0; lp.bottomMargin = 0
            fab.layoutParams = lp
        }
    }

    private fun saveFabPosition() {
        val maxX = (root.width - fab.width).coerceAtLeast(1)
        val maxY = (root.height - fab.height).coerceAtLeast(1)
        val lp = fab.layoutParams as FrameLayout.LayoutParams
        getSharedPreferences("ghuychess", MODE_PRIVATE).edit()
            .putFloat("fab_x_norm", (lp.leftMargin.toFloat() / maxX).coerceIn(0f, 1f))
            .putFloat("fab_y_norm", (lp.topMargin.toFloat() / maxY).coerceIn(0f, 1f))
            .apply()
    }

    private fun toggleMusic() {
        try {
            if (chillPlayer == null) chillPlayer = MediaPlayer.create(this, R.raw.sakura_chill)?.apply { isLooping = true }
            val player = chillPlayer
            if (player == null) { Toast.makeText(this, "Không tải được nhạc Chill", Toast.LENGTH_SHORT).show(); return }
            if (chillPlaying) { player.pause(); chillPlaying = false; Toast.makeText(this, "Đã tạm dừng nhạc", Toast.LENGTH_SHORT).show() }
            else { player.start(); chillPlaying = true; Toast.makeText(this, "Đang phát Sakura Chill", Toast.LENGTH_SHORT).show() }
        } catch (e: Exception) { Toast.makeText(this, "Lỗi phát nhạc: " + e.message, Toast.LENGTH_LONG).show() }
    }
    private fun rounded(stroke: Int, fill: Int, radius: Int) = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(radius).toFloat(); setStroke(dp(1), stroke)
    }

    private fun statusBarHeight(): Int {
        val id = resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (id > 0) resources.getDimensionPixelSize(id) else 0
    }

    override fun onBackPressed() {
        when {
            menuVisible -> toggleMenu(false)
            ::web.isInitialized && web.canGoBack() -> web.goBack()
            else -> super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::web.isInitialized) { web.stopLoading(); web.destroy() }
        chillPlayer?.release(); chillPlayer = null; chillPlaying = false
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}


private class SakuraPetalView(context: android.content.Context) : View(context) {
 private data class Petal(var x:Float,var y:Float,var size:Float,var speed:Float,var sway:Float,var phase:Float,var alpha:Int)
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG); private val petals=ArrayList<Petal>(); private var phase=0f
 private val animator=ValueAnimator.ofFloat(0f,1f).apply { duration=16000L; repeatCount=ValueAnimator.INFINITE; interpolator=LinearInterpolator(); addUpdateListener { tick(); invalidate() } }
 init { isClickable=false; isFocusable=false; val r=java.util.Random(27); repeat(28){petals.add(Petal(r.nextFloat(),r.nextFloat(),5f+r.nextFloat()*8f,.0007f+r.nextFloat()*.0013f,.012f+r.nextFloat()*.018f,r.nextFloat()*6.28f,95+r.nextInt(90)))}; animator.start() }
 private fun tick(){phase+=.035f;for(p in petals){p.y+=p.speed*2.5f;p.x+=kotlin.math.sin(phase+p.phase)*p.sway*.012f;if(p.y>1.08f){p.y=-.06f;p.x=(p.x+.37f)%1f};if(p.x<-.05f)p.x=1.05f else if(p.x>1.05f)p.x=-.05f}}
 override fun onDraw(c:Canvas){super.onDraw(c);val w=width.toFloat();val h=height.toFloat();for(p in petals){c.save();c.translate(p.x*w,p.y*h);c.rotate((phase*24f+p.phase*57f)%360f);paint.color=Color.argb(p.alpha,244,157,188);c.drawOval(RectF(-p.size*.55f,-p.size,p.size*.55f,p.size),paint);paint.color=Color.argb(p.alpha/2,255,224,235);c.drawOval(RectF(-p.size*.22f,-p.size*.72f,p.size*.22f,p.size*.72f),paint);c.restore()}}
 override fun onDetachedFromWindow(){animator.cancel();super.onDetachedFromWindow()}
}
