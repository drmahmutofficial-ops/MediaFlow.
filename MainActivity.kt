package com.mediaflow.app

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 15, 30)
    private val panel = Color.rgb(22, 30, 52)
    private val accent = Color.rgb(105, 110, 255)
    private val muted = Color.rgb(164, 174, 198)

    private lateinit var root: LinearLayout
    private lateinit var body: LinearLayout
    private lateinit var urlInput: EditText
    private lateinit var status: TextView
    private lateinit var videoChoice: TextView
    private lateinit var audioChoice: TextView
    private var selectedFormat = "MP4"
    private var currentPage = "home"
    private val handler = Handler(Looper.getMainLooper())
    private val refreshTask = object : Runnable {
        override fun run() {
            if (currentPage == "downloads") renderDownloads()
            handler.postDelayed(this, 1200)
        }
    }

    private val prefs by lazy { getSharedPreferences("mediaflow", Context.MODE_PRIVATE) }
    private val downloadManager by lazy { getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildShell()
        showHome()
        handler.post(refreshTask)
    }

    override fun onDestroy() {
        handler.removeCallbacks(refreshTask)
        super.onDestroy()
    }

    private fun buildShell() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(12))
            setBackgroundColor(bg)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "MediaFlow"
            textSize = 27f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        header.addView(brand, LinearLayout.LayoutParams(0, dp(48), 1f))
        val version = TextView(this).apply {
            text = "v1.1"
            textSize = 12f
            setTextColor(muted)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = rounded(panel, 20)
        }
        header.addView(version)
        root.addView(header)

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = rounded(panel, 14)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        val home = navButton("الرئيسية") { showHome() }
        val downloads = navButton("التنزيلات") { showDownloads() }
        nav.addView(home, LinearLayout.LayoutParams(0, dp(44), 1f))
        nav.addView(downloads, LinearLayout.LayoutParams(0, dp(44), 1f))
        root.addView(nav, LinearLayout.LayoutParams(-1, dp(52)).apply {
            topMargin = dp(12)
            bottomMargin = dp(12)
        })

        val scroll = ScrollView(this)
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(2), 0, dp(12))
        }
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val footer = TextView(this).apply {
            text = "MEDIAFLOW  •  DOWNLOAD MANAGER"
            textSize = 10f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, 0)
        }
        root.addView(footer)
        setContentView(root)
    }

    private fun showHome() {
        currentPage = "home"
        body.removeAllViews()
        body.addView(text("نزّل ملفاتك بسهولة", 23f, Color.WHITE, true), lp(-1, dp(42)))
        body.addView(text("أدخل رابط ملف وسائط مباشر تملك حق تنزيله.", 14f, muted), lp(-1, dp(34)))

        val card = card()
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(dp(16), dp(16), dp(16), dp(16))
        card.addView(text("رابط الملف", 15f, Color.WHITE, true), lp(-1, dp(30)))
        urlInput = EditText(this).apply {
            hint = "https://example.com/video.mp4"
            textSize = 14f
            singleLine = true
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setPadding(dp(12), 0, dp(12), 0)
            background = rounded(Color.rgb(34, 43, 68), 12)
            inputType =  Uri.encode("textUri").let { android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI }
        }
        card.addView(urlInput, lp(-1, dp(52)))
        body.addView(card, lp(-1, -2))

        body.addView(space(18))
        body.addView(text("صيغة التنزيل", 16f, Color.WHITE, true), lp(-1, dp(34)))
        val choices = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        videoChoice = formatChoice("▶  فيديو MP4", "MP4")
        audioChoice = formatChoice("♫  صوت MP3", "MP3")
        choices.addView(videoChoice, LinearLayout.LayoutParams(0, dp(58), 1f).apply { marginEnd = dp(6) })
        choices.addView(audioChoice, LinearLayout.LayoutParams(0, dp(58), 1f).apply { marginStart = dp(6) })
        body.addView(choices, lp(-1, dp(58)))
        updateFormatButtons()

        val download = button("بدء التنزيل") { startDownload() }
        body.addView(download, lp(-1, dp(56)).apply { topMargin = dp(20) })
        status = text("جاهز لاستقبال الرابط", 14f, muted).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(10))
        }
        body.addView(status, lp(-1, dp(52)))

        val info = card()
        info.orientation = LinearLayout.VERTICAL
        info.setPadding(dp(14), dp(14), dp(14), dp(14))
        info.addView(text("معلومات مهمة", 14f, Color.WHITE, true), lp(-1, dp(28)))
        info.addView(text(
            "• يدعم روابط ملفات MP4 وMP3 المباشرة عبر HTTP/HTTPS.\n" +
            "• لا يستخرج الصوت من فيديو في هذه النسخة.\n" +
            "• لا ينزّل من صفحات YouTube ولا يتجاوز DRM أو قيود المنصات.\n" +
            "• التنزيلات تظهر في صفحة التنزيلات وفي مجلد Downloads.",
            12f, muted
        ), lp(-1, -2))
        body.addView(info, lp(-1, -2))
    }

    private fun showDownloads() {
        currentPage = "downloads"
        renderDownloads()
    }

    private fun renderDownloads() {
        if (!::body.isInitialized || currentPage != "downloads") return
        body.removeAllViews()
        body.addView(text("التنزيلات", 23f, Color.WHITE, true), lp(-1, dp(42)))
        body.addView(text("تابع تقدم ملفاتك وافتح ما اكتمل تنزيله.", 14f, muted), lp(-1, dp(34)))

        val ids = savedIds()
        if (ids.isEmpty()) {
            val empty = card()
            empty.orientation = LinearLayout.VERTICAL
            empty.gravity = Gravity.CENTER
            empty.setPadding(dp(18), dp(28), dp(18), dp(28))
            empty.addView(text("لا توجد تنزيلات بعد", 17f, Color.WHITE, true))
            empty.addView(text("ابدأ بتنزيل ملف من الصفحة الرئيسية.", 13f, muted))
            body.addView(empty, lp(-1, -2))
            return
        }

        ids.sortedDescending().forEach { id ->
            val query = DownloadManager.Query().setFilterById(id)
            val cursor = downloadManager.query(query)
            var title = "ملف وسائط"
            var statusCode = -1
            var downloaded = 0L
            var total = -1L
            var localUri: Uri? = null
            var reason = 0
            cursor?.use {
                if (it.moveToFirst()) {
                    title = it.getString(it.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE)) ?: title
                    statusCode = it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                    downloaded = it.getLong(it.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                    total = it.getLong(it.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                    reason = it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
                    val uriIndex = it.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)
                    if (uriIndex >= 0 && !it.isNull(uriIndex)) localUri = Uri.parse(it.getString(uriIndex))
                }
            }
            if (statusCode == -1) {
                removeId(id)
                return@forEach
            }

            val item = card()
            item.orientation = LinearLayout.VERTICAL
            item.setPadding(dp(14), dp(14), dp(14), dp(14))
            item.addView(text(title, 15f, Color.WHITE, true), lp(-1, dp(30)))
            val statusText = when (statusCode) {
                DownloadManager.STATUS_PENDING -> "بانتظار البدء"
                DownloadManager.STATUS_RUNNING -> "جارٍ التنزيل"
                DownloadManager.STATUS_PAUSED -> "متوقف مؤقتاً"
                DownloadManager.STATUS_SUCCESSFUL -> "اكتمل التنزيل"
                DownloadManager.STATUS_FAILED -> "فشل التنزيل (رمز $reason)"
                else -> "حالة غير معروفة"
            }
            item.addView(text(statusText, 13f, if (statusCode == DownloadManager.STATUS_SUCCESSFUL) Color.rgb(91, 220, 160) else muted), lp(-1, dp(26)))
            if (total > 0 && statusCode != DownloadManager.STATUS_SUCCESSFUL) {
                val percent = ((downloaded * 100) / total).toInt().coerceIn(0, 100)
                val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                    max = 100
                    this.progress = percent
                }
                item.addView(progress, lp(-1, dp(8)))
                item.addView(text("$percent%  •  ${formatBytes(downloaded)} / ${formatBytes(total)}", 11f, muted), lp(-1, dp(24)))
            } else if (statusCode == DownloadManager.STATUS_SUCCESSFUL) {
                item.addView(text(formatBytes(downloaded), 11f, muted), lp(-1, dp(24)))
            }

            val actions = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.END
            }
            if (statusCode == DownloadManager.STATUS_SUCCESSFUL) {
                actions.addView(smallButton("فتح") { openDownload(id, localUri, title) })
                actions.addView(smallButton("مشاركة") { shareDownload(id, localUri) })
            }
            if (statusCode == DownloadManager.STATUS_FAILED) {
                actions.addView(smallButton("إزالة من القائمة") { removeId(id); renderDownloads() })
            }
            item.addView(actions, lp(-1, dp(42)))
            body.addView(item, lp(-1, -2).apply { bottomMargin = dp(10) })
        }
    }

    private fun startDownload() {
        val raw = urlInput.text.toString().trim()
        val uri = runCatching { Uri.parse(raw) }.getOrNull()
        if (raw.isBlank() || uri == null ||
            (uri.scheme != "https" && uri.scheme != "http") || uri.host.isNullOrBlank()) {
            status.text = "أدخل رابط HTTP أو HTTPS صحيحاً"
            return
        }
        val path = uri.path?.lowercase(Locale.ROOT) ?: ""
        val valid = if (selectedFormat == "MP4") path.endsWith(".mp4") else path.endsWith(".mp3")
        if (!valid) {
            status.text = if (selectedFormat == "MP4")
                "رابط الفيديو يجب أن ينتهي بـ .mp4"
            else "رابط الصوت يجب أن ينتهي بـ .mp3"
            return
        }
        try {
            val filename = uri.lastPathSegment?.takeIf { it.isNotBlank() }
                ?: if (selectedFormat == "MP4") "mediaflow_video.mp4" else "mediaflow_audio.mp3"
            val request = DownloadManager.Request(uri)
                .setTitle(filename)
                .setDescription("MediaFlow")
                .setMimeType(if (selectedFormat == "MP4") "video/mp4" else "audio/mpeg")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, filename)
            val id = downloadManager.enqueue(request)
            val ids = savedIds().toMutableSet()
            ids.add(id)
            prefs.edit().putStringSet("download_ids", ids.map { it.toString() }.toSet()).apply()
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
                .hideSoftInputFromWindow(urlInput.windowToken, 0)
            status.text = "بدأ التنزيل. يمكنك متابعة تقدمه من صفحة التنزيلات."
            Toast.makeText(this, "تمت إضافة الملف إلى التنزيلات", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            status.text = "تعذر بدء التنزيل: ${e.localizedMessage ?: "خطأ غير معروف"}"
        }
    }

    private fun openDownload(id: Long, uri: Uri?, title: String) {
        val fileUri = uri ?: downloadManager.getUriForDownloadedFile(id)
        if (fileUri == null) {
            Toast.makeText(this, "تعذر العثور على الملف", Toast.LENGTH_SHORT).show()
            return
        }
        val mime = if (title.lowercase().endsWith(".mp3")) "audio/mpeg" else "video/mp4"
        val intent = Intent(Intent.ACTION_VIEW).setDataAndType(fileUri, mime)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        runCatching { startActivity(intent) }.onFailure {
            Toast.makeText(this, "لا يوجد تطبيق مناسب لفتح هذا الملف", Toast.LENGTH_LONG).show()
        }
    }

    private fun shareDownload(id: Long, uri: Uri?) {
        val fileUri = uri ?: downloadManager.getUriForDownloadedFile(id)
        if (fileUri == null) return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "*/*"
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "مشاركة الملف"))
    }

    private fun formatChoice(label: String, value: String) = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = 14f
        setTextColor(Color.WHITE)
        background = rounded(panel, 14)
        setOnClickListener {
            selectedFormat = value
            updateFormatButtons()
            status.text = if (value == "MP4") "اختر رابط ملف MP4 مباشر."
                else "اختر رابط ملف MP3 مباشر."
        }
    }

    private fun updateFormatButtons() {
        videoChoice.background = rounded(if (selectedFormat == "MP4") accent else panel, 14)
        audioChoice.background = rounded(if (selectedFormat == "MP3") accent else panel, 14)
    }

    private fun navButton(label: String, action: () -> Unit) = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = 14f
        setTextColor(Color.WHITE)
        setOnClickListener(action)
    }

    private fun button(label: String, action: () -> Unit) = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = 16f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE)
        background = rounded(accent, 16)
        setOnClickListener { action() }
    }

    private fun smallButton(label: String, action: () -> Unit) = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = 12f
        setTextColor(Color.WHITE)
        background = rounded(Color.rgb(48, 60, 92), 10)
        setPadding(dp(12), 0, dp(12), 0)
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-2, dp(34)).apply { marginStart = dp(8) }
    }

    private fun savedIds(): Set<Long> =
        prefs.getStringSet("download_ids", emptySet())?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet()

    private fun removeId(id: Long) {
        val ids = savedIds().toMutableSet()
        ids.remove(id)
        prefs.edit().putStringSet("download_ids", ids.map { it.toString() }.toSet()).apply()
    }

    private fun formatBytes(bytes: Long): String {
        if (bytes < 0) return "—"
        if (bytes < 1024) return "$bytes B"
        if (bytes < 1024 * 1024) return String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    }

    private fun card() = LinearLayout(this).apply { background = rounded(panel, 18) }
    private fun text(s: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }
    private fun space(height: Int) = View(this).apply { layoutParams = lp(1, dp(height)) }
    private fun lp(width: Int, height: Int) = LinearLayout.LayoutParams(width, height)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
