package ru.zugr09.redmond

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import java.net.*
import java.util.Collections
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var titleText: TextView
    private lateinit var statusText: TextView
    private lateinit var darkToggleBtn: TextView
    private lateinit var overlayLayout: LinearLayout
    private lateinit var overlayStatus: TextView

    private val prefs by lazy { getSharedPreferences("redmond_oled_prefs", Context.MODE_PRIVATE) }
    private var darkWebMode: Boolean
        get() = prefs.getBoolean("dark_web", true)
        set(value) = prefs.edit().putBoolean("dark_web", value).apply()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            window.statusBarColor = Color.BLACK
            window.navigationBarColor = Color.BLACK
        } catch (_: Throwable) {}

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.BLACK)
            setPadding(36, 24, 36, 24)
            gravity = Gravity.CENTER_VERTICAL
        }

        val titleBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        titleText = TextView(this).apply {
            text = prefs.getString("robot_name", "Redmond RV-R670S")
            setTextColor(Color.parseColor("#E8EAED"))
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
        }

        statusText = TextView(this).apply {
            text = prefs.getString("saved_ip", "Сканирование локальной сети...")
            setTextColor(Color.parseColor("#4CAF50"))
            textSize = 12f
        }

        titleBox.addView(titleText)
        titleBox.addView(statusText)

        darkToggleBtn = TextView(this).apply {
            text = if (darkWebMode) "OLED" else "Свет"
            setTextColor(Color.parseColor("#9AA0A6"))
            textSize = 13f
            setPadding(24, 14, 24, 14)
            setOnClickListener {
                darkWebMode = !darkWebMode
                text = if (darkWebMode) "OLED" else "Свет"
                applyDarkCss()
            }
        }

        val settingsBtn = TextView(this).apply {
            text = "⚙"
            setTextColor(Color.parseColor("#E8EAED"))
            textSize = 20f
            setPadding(28, 10, 12, 10)
            setOnClickListener { showManualDialog() }
        }

        topBar.addView(titleBox)
        topBar.addView(darkToggleBtn)
        topBar.addView(settingsBtn)

        val divider = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2)
            setBackgroundColor(Color.parseColor("#1A1A1A"))
        }

        val frame = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            setBackgroundColor(Color.BLACK)
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            android.webkit.CookieManager.getInstance().setAcceptCookie(true)
            android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    applyDarkCss()
                    injectAutoLoginAndReadName()
                }
            }
        }

        overlayLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setPadding(48, 48, 48, 48)
        }
        val spinner = ProgressBar(this)
        overlayStatus = TextView(this).apply {
            text = "Ищем Zigma / Redmond в сети..."
            setTextColor(Color.parseColor("#BDBDBD"))
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 0)
        }
        overlayLayout.addView(spinner)
        overlayLayout.addView(overlayStatus)

        frame.addView(webView)
        frame.addView(overlayLayout)

        root.addView(topBar)
        root.addView(divider)
        root.addView(frame)
        setContentView(root)

        startDiscovery()
    }
    private fun startDiscovery() {
        overlayLayout.visibility = View.VISIBLE
        val savedIp = prefs.getString("saved_ip", null)
        val executor = Executors.newFixedThreadPool(32)
        val found = AtomicBoolean(false)

        Thread {
            try {
                if (!savedIp.isNullOrBlank()) {
                    if (savedIp.any { it.isLetter() }) {
                        found.set(true)
                        runOnUiThread {
                            statusText.text = savedIp.removePrefix("https://").removePrefix("http://")
                            overlayLayout.visibility = View.GONE
                            webView.loadUrl(buildTargetUrl(savedIp))
                        }
                        executor.shutdownNow()
                        return@Thread
                    } else if (checkPortOpen(savedIp, 8765, 350)) {
                        found.set(true)
                        val name = fetchRobotName(savedIp)
                        runOnUiThread { onRobotFound(savedIp, name) }
                        executor.shutdownNow()
                        return@Thread
                    }
                }


                val subnet = detectLocalSubnet() ?: "10.10.0"
                runOnUiThread { overlayStatus.text = "Сканируем подсеть $subnet.x:8765..." }

                for (i in 1..254) {
                    val host = "$subnet.$i"
                    executor.submit {
                        if (!found.get() && checkPortOpen(host, 8765, 280)) {
                            if (found.compareAndSet(false, true)) {
                                val name = fetchRobotName(host)
                                runOnUiThread { onRobotFound(host, name) }
                            }
                        }
                    }
                }

                Thread.sleep(2600)
                if (!found.get()) {
                    runOnUiThread {
                        overlayStatus.text = "Пылесос не найден автоматически.\nУкажите IP вручную."
                        showManualDialog()
                    }
                }
            } catch (e: Throwable) {
                runOnUiThread {
                    overlayStatus.text = "Ошибка поиска: ${e.message}"
                    showManualDialog()
                }
            } finally {
                try { executor.shutdownNow() } catch (_: Throwable) {}
            }
        }.start()
    }

    private fun checkPortOpen(ip: String, port: Int, timeoutMs: Int): Boolean {
        return try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(ip, port), timeoutMs)
                true
            }
        } catch (_: Throwable) {
            false
        }
    }

    private fun fetchRobotName(ip: String): String {
        return try {
            val conn = URL("http://$ip:8765/").openConnection() as HttpURLConnection
            conn.connectTimeout = 800
            conn.readTimeout = 800
            val html = conn.inputStream.bufferedReader().readText()
            val match = Regex("<title>(.*?)</title>", RegexOption.IGNORE_CASE).find(html)
            val title = match?.groupValues?.get(1)?.trim()
            if (!title.isNullOrBlank() && title != "Zigma Free") title else "Redmond RV-R670S"
        } catch (_: Throwable) {
            prefs.getString("robot_name", "Redmond RV-R670S") ?: "Redmond RV-R670S"
        }
    }

    private fun detectLocalSubnet(): String? {
        return try {
            val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
            for (intf in interfaces) {
                if (!intf.isUp || intf.isLoopback) continue
                for (addr in Collections.list(intf.inetAddresses)) {
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        val ip = addr.hostAddress ?: continue
                        val parts = ip.split(".")
                        if (parts.size == 4) return "${parts[0]}.${parts[1]}.${parts[2]}"
                    }
                }
            }
            null
        } catch (_: Throwable) {
            null
        }
    }

    private fun onRobotFound(ip: String, detectedName: String) {
        prefs.edit().putString("saved_ip", ip).putString("robot_name", detectedName).apply()
        titleText.text = detectedName
        statusText.text = "$ip:8765 • В сети"

        val savedPass = prefs.getString("saved_pass", null)
        if (savedPass.isNullOrBlank()) {
            showPasswordPrompt(ip, detectedName)
        } else {
            overlayLayout.visibility = View.GONE
            webView.loadUrl("http://$ip:8765/")
        }
    }

    private fun showPasswordPrompt(ip: String, robotName: String) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0A0A"))
            setPadding(52, 40, 52, 24)
        }
        val info = TextView(this).apply {
            text = "Обнаружен агент по адресу $ip:8765.\nВведите пароль доступа:"
            setTextColor(Color.parseColor("#BDBDBD"))
            textSize = 14f
            setPadding(0, 0, 0, 28)
        }
        val passInput = EditText(this).apply {
            hint = "Пароль доступа"
            setHintTextColor(Color.parseColor("#666666"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#161616"))
            setPadding(32, 28, 32, 28)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        container.addView(info)
        container.addView(passInput)

        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Найден: $robotName")
            .setView(container)
            .setCancelable(false)
            .setPositiveButton("Подключиться") { _, _ ->
                val pwd = passInput.text.toString().trim()
                if (pwd.isNotEmpty()) prefs.edit().putString("saved_pass", pwd).commit()
                overlayLayout.visibility = View.GONE
                webView.loadUrl("http://$ip:8765/")
            }
            .setNeutralButton("Указать IP") { _, _ -> showManualDialog() }
            .show()
    }

    private fun showManualDialog() {
        var dialog: AlertDialog? = null

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0A0A"))
            setPadding(52, 36, 52, 24)
        }

        val addrLabel = TextView(this).apply {
            text = "Введите IP-адрес или домен:"
            setTextColor(Color.parseColor("#9AA0A6"))
            textSize = 12f
            setPadding(0, 0, 0, 12)
        }

        val ipInput = EditText(this).apply {
            hint = "192.168.1.50 или robot.domain.ru"
            setText(prefs.getString("saved_ip", ""))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#666666"))
            setBackgroundColor(Color.parseColor("#161616"))
            setPadding(28, 24, 28, 24)
        }

        val passLabel = TextView(this).apply {
            text = "Пароль доступа:"
            setTextColor(Color.parseColor("#9AA0A6"))
            textSize = 12f
            setPadding(0, 24, 0, 12)
        }

        val passInput = EditText(this).apply {
            hint = "Пароль от веб-панели"
            setText(prefs.getString("saved_pass", ""))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#666666"))
            setBackgroundColor(Color.parseColor("#161616"))
            setPadding(28, 24, 28, 24)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        val localScanBtn = TextView(this).apply {
            text = "🔍 Локальный поиск"
            setTextColor(Color.parseColor("#4CAF50"))
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#142416"))
            setPadding(28, 26, 28, 26)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.topMargin = 32
            layoutParams = lp
            setOnClickListener {
                val pwd = passInput.text.toString().trim()
                if (pwd.isNotEmpty()) prefs.edit().putString("saved_pass", pwd).commit()
                prefs.edit().remove("saved_ip").commit()
                dialog?.dismiss()
                startDiscovery()
            }
        }

        container.addView(addrLabel)
        container.addView(ipInput)
        container.addView(passLabel)
        container.addView(passInput)
        container.addView(localScanBtn)

        dialog = AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Подключение к роботу")
            .setView(container)
            .setPositiveButton("Сохранить") { _, _ ->
                val rawAddr = ipInput.text.toString().trim().trimEnd('/')
                val newPass = passInput.text.toString().trim()
                prefs.edit().putString("saved_ip", rawAddr).putString("saved_pass", newPass).commit()
                statusText.text = rawAddr.removePrefix("https://").removePrefix("http://")
                titleText.text = prefs.getString("robot_name", "Redmond RV-R670S")
                overlayLayout.visibility = View.GONE
                webView.loadUrl(buildTargetUrl(rawAddr))
            }
            .setNegativeButton("Отмена", null)
            .create()

        dialog.show()
    }

    private fun buildTargetUrl(addr: String): String {
        val clean = addr.trim().trimEnd('/')
        return when {
            clean.startsWith("http://") || clean.startsWith("https://") -> "$clean/"
            clean.any { it.isLetter() } -> "https://$clean/"
            else -> "http://$clean:8765/"
        }
    }


    private fun applyDarkCss() {
        val darkCss = if (darkWebMode) "html{filter:invert(0.93) hue-rotate(180deg)!important;background:#000!important}img,canvas,svg{filter:invert(1) hue-rotate(180deg)!important}" else ""
        val js = """
            (function(){
                let s = document.getElementById('oled-dark');
                if(!s){ s = document.createElement('style'); s.id = 'oled-dark'; (document.head || document.documentElement).appendChild(s); }
                s.textContent = 'body,html{max-width:100vw!important;overflow-x:hidden!important} $darkCss';
                const stackCards = () => {
                    document.querySelectorAll('div, section, main').forEach(el => {
                        if (el.closest('nav, footer, header') || el.querySelector('nav') || el.dataset.stacked) return;
                        const cs = window.getComputedStyle(el);
                        if ((cs.display === 'grid' || (cs.display === 'flex' && cs.flexDirection === 'row')) && el.children.length >= 2) {
                            const r0 = el.children[0].getBoundingClientRect();
                            const r1 = el.children[1].getBoundingClientRect();
                            if (r0.width > 90 && r1.width > 90 && Math.abs(r0.top - r1.top) < 35) {
                                el.dataset.stacked = '1';
                                el.style.setProperty('display', 'flex', 'important');
                                el.style.setProperty('flex-direction', 'column', 'important');
                                el.style.setProperty('gap', '14px', 'important');
                                Array.from(el.children).forEach(c => {
                                    c.style.setProperty('width', '100%', 'important');
                                    c.style.setProperty('max-width', '100%', 'important');
                                    c.style.setProperty('flex', 'none', 'important');
                                });
                            }
                        }
                    });
                };
                stackCards();
                setTimeout(stackCards, 800);
                setTimeout(stackCards, 2000);
                if (!window._cardObserver && document.body) {
                    window._cardObserver = new MutationObserver(() => stackCards());
                    window._cardObserver.observe(document.body, { childList: true, subtree: true });
                }
            })();
        """.trimIndent()
        webView.evaluateJavascript(js, null)
    }


    private fun injectAutoLoginAndReadName() {
        val savedPass = prefs.getString("saved_pass", "") ?: ""
        val escapedPass = savedPass.replace("'", "")
        val js = """
            (function() {
                const pwd = '$escapedPass';
                let attempts = 0;
                const timer = setInterval(() => {
                    attempts++;
                    const input = document.querySelector('input[type="password"]');
                    if (input && pwd.length > 0) {
                        const nativeSetter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;
                        nativeSetter.call(input, pwd);
                        input.dispatchEvent(new Event('input', { bubbles: true }));
                        const btns = Array.from(document.querySelectorAll('button'));
                        const connectBtn = btns.find(b => b.innerText && (b.innerText.includes('Подключиться') || b.innerText.includes('Connect')));
                        if (connectBtn) connectBtn.click();
                    }
                    const h1 = document.querySelector('h1');
                    if (h1 && h1.innerText && h1.innerText.trim().length > 2 && !h1.innerText.includes('Робот-пылесос')) {
                        window._detectedRobotName = h1.innerText.trim();
                    }
                    if (attempts > 15) clearInterval(timer);
                }, 400);
            })();
        """.trimIndent()
        webView.evaluateJavascript(js) {
            webView.postDelayed({
                webView.evaluateJavascript("window._detectedRobotName || ''") { res ->
                    val clean = res?.trim('"')?.trim() ?: ""
                    if (clean.isNotEmpty() && clean != "null") {
                        titleText.text = clean
                        prefs.edit().putString("robot_name", clean).apply()
                    }
                }
            }, 2500)
        }
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onPause() {
        super.onPause()
        android.webkit.CookieManager.getInstance().flush()
    }
}

                    
