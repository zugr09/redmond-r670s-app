package ru.zugr09.redmond

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowInsetsController
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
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

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.setSystemBarsAppearance(
                0,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            )
        }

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
            text = prefs.getString("robot_name", "Поиск пылесоса...")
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
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            setBackgroundColor(Color.BLACK)
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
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
        val executor = Executors.newFixedThreadPool(48)
        val found = AtomicBoolean(false)

        Thread {
            if (!savedIp.isNullOrBlank() && checkPortOpen(savedIp, 8765, 350)) {
                found.set(true)
                val name = fetchRobotName(savedIp)
                runOnUiThread { onRobotFound(savedIp, name) }
                executor.shutdownNow()
                return@Thread
            }

            val subnet = detectLocalSubnet() ?: "10.10.0"
            runOnUiThread {
                overlayStatus.text = "Сканируем подсеть $subnet.x:8765..."
            }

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
                    overlayStatus.text = "Пылесос не найден автоматически.\nПроверьте Wi-Fi или укажите IP вручную."
                    showManualDialog()
                }
            }
            executor.shutdownNow()
        }.start()
    }

    private fun checkPortOpen(ip: String, port: Int, timeoutMs: Int): Boolean {
        return try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(ip, port), timeoutMs)
                true
            }
        } catch (_: Exception) {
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
        } catch (_: Exception) {
            prefs.getString("robot_name", "Redmond RV-R670S") ?: "Redmond RV-R670S"
        }
    }

    private fun detectLocalSubnet(): String? {
        return try {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return null
            val props: LinkProperties = cm.getLinkProperties(network) ?: return null
            for (linkAddr in props.linkAddresses) {
                val addr = linkAddr.address
                if (addr is Inet4Address && !addr.isLoopbackAddress) {
                    val parts = addr.hostAddress?.split(".") ?: continue
                    if (parts.size == 4) return "${parts[0]}.${parts[1]}.${parts[2]}"
                }
            }
            null
        } catch (_: Exception) {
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
                if (pwd.isNotEmpty()) {
                    prefs.edit().putString("saved_pass", pwd).apply()
                }
                overlayLayout.visibility = View.GONE
                webView.loadUrl("http://$ip:8765/")
            }
            .setNeutralButton("Указать IP") { _, _ ->
                showManualDialog()
            }
            .show()
    }

    private fun showManualDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0A0A"))
            setPadding(52, 36, 52, 16)
        }

        val ipInput = EditText(this).apply {
            hint = "IP адрес (например 10.10.0.56)"
            setText(prefs.getString("saved_ip", "10.10.0.56"))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setBackgroundColor(Color.parseColor("#161616"))
            setPadding(28, 24, 28, 24)
        }

        val passInput = EditText(this).apply {
            hint = "Пароль доступа"
            setText(prefs.getString("saved_pass", ""))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setBackgroundColor(Color.parseColor("#161616"))
            setPadding(28, 24, 28, 24)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        val spacer = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(1, 24)
        }

        container.addView(ipInput)
        container.addView(spacer)
        container.addView(passInput)

        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Настройки подключения")
            .setView(container)
            .setPositiveButton("Сохранить") { _, _ ->
                val newIp = ipInput.text.toString().trim().removePrefix("http://").substringBefore(":")
                val newPass = passInput.text.toString().trim()
                prefs.edit()
                    .putString("saved_ip", newIp)
                    .putString("saved_pass", newPass)
                    .apply()
                statusText.text = "$newIp:8765"
                overlayLayout.visibility = View.GONE
                webView.loadUrl("http://$newIp:8765/")
            }
            .setNeutralButton("Автопоиск") { _, _ ->
                prefs.edit().remove("saved_ip").apply()
                startDiscovery()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun applyDarkCss() {
        val js = if (darkWebMode) {
            """
            (function() {
                let st = document.getElementById('oled-dark-style');
                if (!st) {
                    st = document.createElement('style');
                    st.id = 'oled-dark-style';
                    document.head.appendChild(st);
                }
                st.innerHTML = 'html { filter: invert(0.93) hue-rotate(180deg) contrast(1.05); background: #000 !important; } img, canvas, svg { filter: invert(1) hue-rotate(180deg); }';
            })();
            """.trimIndent()
        } else {
            "document.getElementById('oled-dark-style')?.remove();"
        }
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
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
