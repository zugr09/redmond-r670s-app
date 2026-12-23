package ru.zugr09.redmond

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class MainActivity : Activity() {

    private val statusHandler = Handler(Looper.getMainLooper())
    private var statusPoller: Runnable? = null

    private fun tr(key: String, vararg args: Any): String {
        val lang = Locale.getDefault().language.lowercase()
        val raw = when (lang) {
            "ru" -> when (key) {
                "local_net" -> "Локальная сеть"
                "light" -> "Светлая"
                "searching" -> "Ищем Redmond RV-R670S..."
                "scanning_init" -> "Сканируем локальную сеть (порт 8765)"
                "retry" -> "Повторить поиск"
                "manual" -> "Ввести адрес или домен"
                "connecting" -> "Подключаемся к роботу..."
                "checking_saved" -> "Проверяем сохранённый адрес"
                "scanning_range" -> "Сканируем %s.1 — %s.254 (порт 8765)"
                "not_found" -> "Робот не найден"
                "check_wifi" -> "Проверьте Wi-Fi или укажите адрес вручную"
                "pwd_hint" -> "Введите пароль от панели пылесоса"
                "found_title" -> "Найден %s (%s)"
                "save_pwd_msg" -> "Сохранить пароль для автоматического входа?"
                "connect" -> "Подключиться"
                "later" -> "Позже"
                "enter_addr" -> "Введите IP-адрес или домен:"
                "addr_hint" -> "192.168.1.50 или robot.domain.ru"
                "access_pwd" -> "Пароль доступа:"
                "web_pwd_hint" -> "Пароль от веб-панели"
                "local_scan" -> "🔍 Локальный поиск"
                "conn_title" -> "Подключение к роботу"
                "save" -> "Сохранить"
                "cancel" -> "Отмена"
                "st_online" -> "● На связи · "
                "st_sleep" -> "● Сон · "
                "st_offline" -> "● Нет связи · "
                "st_wait" -> "● Подключение · "
                else -> key
            }
            "es" -> when (key) {
                "local_net" -> "Red local"
                "light" -> "Claro"
                "searching" -> "Buscando robot..."
                "scanning_init" -> "Escaneando red local (puerto 8765)"
                "retry" -> "Reintentar búsqueda"
                "manual" -> "Introducir IP o dominio"
                "connecting" -> "Conectando al robot..."
                "checking_saved" -> "Comprobando dirección guardada"
                "scanning_range" -> "Escaneando %s.1 — %s.254 (puerto 8765)"
                "not_found" -> "Robot no encontrado"
                "check_wifi" -> "Comprueba el Wi-Fi o introduce la dirección manualmente"
                "pwd_hint" -> "Contraseña del panel del robot"
                "found_title" -> "Encontrado %s (%s)"
                "save_pwd_msg" -> "¿Guardar contraseña para inicio automático?"
                "connect" -> "Conectar"
                "later" -> "Más tarde"
                "enter_addr" -> "Introduce dirección IP o dominio:"
                "addr_hint" -> "192.168.1.50 o https://dominio.com"
                "access_pwd" -> "Contraseña de acceso:"
                "web_pwd_hint" -> "Contraseña web"
                "local_scan" -> "🔍 Búsqueda local"
                "conn_title" -> "Conexión al robot"
                "save" -> "Guardar"
                "cancel" -> "Cancelar"
                "st_online" -> "● En línea · "
                "st_sleep" -> "● Reposo · "
                "st_offline" -> "● Sin conexión · "
                "st_wait" -> "● Conectando · "
                else -> key
            }
            "fr" -> when (key) {
                "local_net" -> "Réseau local"
                "light" -> "Clair"
                "searching" -> "Recherche du robot..."
                "scanning_init" -> "Analyse du réseau local (port 8765)"
                "retry" -> "Relancer la recherche"
                "manual" -> "Saisir IP ou domaine"
                "connecting" -> "Connexion au robot..."
                "checking_saved" -> "Vérification de l'adresse enregistrée"
                "scanning_range" -> "Analyse %s.1 — %s.254 (port 8765)"
                "not_found" -> "Robot introuvable"
                "check_wifi" -> "Vérifiez le Wi-Fi ou saisissez l'adresse manuellement"
                "pwd_hint" -> "Mot de passe du panneau du robot"
                "found_title" -> "%s trouvé (%s)"
                "save_pwd_msg" -> "Enregistrer le mot de passe pour la connexion auto ?"
                "connect" -> "Connecter"
                "later" -> "Plus tard"
                "enter_addr" -> "Saisissez l'adresse IP ou le domaine :"
                "addr_hint" -> "192.168.1.50 ou robot.domaine.fr"
                "access_pwd" -> "Mot de passe d'accès :"
                "web_pwd_hint" -> "Mot de passe web"
                "local_scan" -> "🔍 Recherche locale"
                "conn_title" -> "Connexion au robot"
                "save" -> "Enregistrer"
                "cancel" -> "Annuler"
                "st_online" -> "● En ligne · "
                "st_sleep" -> "● Veille · "
                "st_offline" -> "● Hors ligne · "
                "st_wait" -> "● Connexion · "
                else -> key
            }
            else -> when (key) {
                "local_net" -> "Local network"
                "light" -> "Light"
                "searching" -> "Searching for robot..."
                "scanning_init" -> "Scanning local network (port 8765)"
                "retry" -> "Retry search"
                "manual" -> "Enter IP or domain"
                "connecting" -> "Connecting to robot..."
                "checking_saved" -> "Checking saved address"
                "scanning_range" -> "Scanning %s.1 — %s.254 (port 8765)"
                "not_found" -> "Robot not found"
                "check_wifi" -> "Check Wi-Fi or enter address manually"
                "pwd_hint" -> "Enter robot web password"
                "found_title" -> "Found %s (%s)"
                "save_pwd_msg" -> "Save password for auto-login?"
                "connect" -> "Connect"
                "later" -> "Later"
                "enter_addr" -> "Enter IP address or domain:"
                "addr_hint" -> "192.168.1.50 or https://domain.com"
                "access_pwd" -> "Access password:"
                "web_pwd_hint" -> "Web interface password"
                "local_scan" -> "🔍 Local network scan"
                "conn_title" -> "Robot connection"
                "save" -> "Save"
                "cancel" -> "Cancel"
                "st_online" -> "● Online · "
                "st_sleep" -> "● Sleep · "
                "st_offline" -> "● Offline · "
                "st_wait" -> "● Connecting · "
                else -> key
            }
        }
        return if (args.isNotEmpty()) String.format(raw, *args) else raw
    }
    private lateinit var prefs: SharedPreferences
    private lateinit var webView: WebView
    private lateinit var overlayLayout: LinearLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var overlayTitle: TextView
    private lateinit var overlaySubtitle: TextView
    private lateinit var retryButton: TextView
    private lateinit var manualButton: TextView
    private lateinit var titleText: TextView
    private lateinit var statusText: TextView
    private lateinit var themeToggleBtn: TextView

    private val isScanning = AtomicBoolean(false)
    private var darkWebMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = Color.parseColor("#000000")
        window.navigationBarColor = Color.parseColor("#000000")

        prefs = getSharedPreferences("redmond_app_prefs", Context.MODE_PRIVATE)
        darkWebMode = prefs.getBoolean("dark_web_mode", true)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#000000"))
            fitsSystemWindows = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(if (darkWebMode) Color.parseColor("#000000") else Color.parseColor("#FFFFFF"))
            setPadding(36, 20, 24, 20)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        titleText = TextView(this).apply {
            text = prefs.getString("robot_name", "Redmond RV-R670S")
            setTextColor(if (darkWebMode) Color.parseColor("#E8EAED") else Color.parseColor("#111111"))
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
        }

        statusText = TextView(this).apply {
            text = tr("local_net")
            setTextColor(Color.parseColor("#4CAF50"))
            textSize = 11f
        }

        titleCol.addView(titleText)
        titleCol.addView(statusText)

        val settingsBtn = TextView(this).apply {
            text = "⚙"
            setTextColor(if (darkWebMode) Color.parseColor("#E8EAED") else Color.parseColor("#111111"))
            textSize = 18f
            setPadding(28, 8, 12, 8)
            setOnClickListener { showManualDialog() }
        }

        themeToggleBtn = TextView(this).apply {
            text = if (darkWebMode) "OLED" else tr("light")
            setTextColor(if (darkWebMode) Color.parseColor("#4CAF50") else Color.parseColor("#5F6368"))
            textSize = 12f
            setPadding(24, 12, 24, 12)
            setBackgroundColor(if (darkWebMode) Color.parseColor("#121212") else Color.parseColor("#F1F3F4"))
            setOnClickListener {
                darkWebMode = !darkWebMode
                prefs.edit().putBoolean("dark_web_mode", darkWebMode).commit()
                text = if (darkWebMode) "OLED" else tr("light")
                setTextColor(if (darkWebMode) Color.parseColor("#4CAF50") else Color.parseColor("#5F6368"))
                setBackgroundColor(if (darkWebMode) Color.parseColor("#121212") else Color.parseColor("#F1F3F4"))
                topBar.setBackgroundColor(if (darkWebMode) Color.parseColor("#000000") else Color.parseColor("#FFFFFF"))
                titleText.setTextColor(if (darkWebMode) Color.parseColor("#E8EAED") else Color.parseColor("#111111"))
                settingsBtn.setTextColor(if (darkWebMode) Color.parseColor("#E8EAED") else Color.parseColor("#111111"))
                applyDarkCss()
            }
        }

        topBar.addView(titleCol)
        topBar.addView(themeToggleBtn)
        topBar.addView(settingsBtn)
        root.addView(topBar)

        val contentFrame = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            setBackgroundColor(Color.parseColor("#000000"))
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#000000"))
            try {
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    settings.isAlgorithmicDarkeningAllowed = false
                }
            } catch (_: Throwable) {}
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    return false
                }

                override fun onPageCommitVisible(view: WebView?, url: String?) {
                    super.onPageCommitVisible(view, url)
                    applyDarkCss()
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    applyDarkCss()
                    injectAutoLoginAndReadName()
                }
            }
        }

        contentFrame.addView(webView)
        overlayLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#000000"))
            setPadding(64, 64, 64, 64)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        progressBar = ProgressBar(this).apply {
            indeterminateTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#4CAF50"))
        }

        overlayTitle = TextView(this).apply {
            text = tr("searching")
            setTextColor(Color.parseColor("#E8EAED"))
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 12)
        }

        overlaySubtitle = TextView(this).apply {
            text = tr("scanning_init")
            setTextColor(Color.parseColor("#9AA0A6"))
            textSize = 13f
            gravity = Gravity.CENTER
        }

        retryButton = TextView(this).apply {
            text = tr("retry")
            setTextColor(Color.parseColor("#000000"))
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setBackgroundColor(Color.parseColor("#4CAF50"))
            setPadding(48, 24, 48, 24)
            visibility = View.GONE
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.topMargin = 40
            layoutParams = lp
            setOnClickListener { startDiscovery() }
        }

        manualButton = TextView(this).apply {
            text = tr("manual")
            setTextColor(Color.parseColor("#E8EAED"))
            textSize = 13f
            setBackgroundColor(Color.parseColor("#161616"))
            setPadding(40, 20, 40, 20)
            visibility = View.GONE
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.topMargin = 20
            layoutParams = lp
            setOnClickListener { showManualDialog() }
        }

        overlayLayout.addView(progressBar)
        overlayLayout.addView(overlayTitle)
        overlayLayout.addView(overlaySubtitle)
        overlayLayout.addView(retryButton)
        overlayLayout.addView(manualButton)
        contentFrame.addView(overlayLayout)

        root.addView(contentFrame)
        setContentView(root)

        startDiscovery()
    }
    private fun startDiscovery() {
        if (!isScanning.compareAndSet(false, true)) return

        overlayLayout.visibility = View.VISIBLE
        progressBar.visibility = View.VISIBLE
        retryButton.visibility = View.GONE
        manualButton.visibility = View.GONE
        overlayTitle.text = tr("connecting")
        overlaySubtitle.text = tr("checking_saved")

        val savedIp = prefs.getString("saved_ip", null)

        Thread {
            val found = AtomicBoolean(false)
            val executor = Executors.newFixedThreadPool(32)

            try {
                if (!savedIp.isNullOrBlank()) {
                    if (savedIp.any { it.isLetter() }) {
                        found.set(true)
                        runOnUiThread {
                            isScanning.set(false)
                            statusText.text = savedIp.removePrefix("https://").removePrefix("http://")
                            overlayLayout.visibility = View.GONE
                            webView.loadUrl(buildTargetUrl(savedIp))
                        }
                        executor.shutdownNow()
                        return@Thread
                    } else {
                        val isAwake = checkPortOpen(savedIp, 8765, 1500)
                        val name = if (isAwake) fetchRobotName(savedIp) else null
                        found.set(true)
                        runOnUiThread {
                            isScanning.set(false)
                            onRobotFound(savedIp, name)
                        }
                        executor.shutdownNow()
                        return@Thread
                    }
                }

                val subnet = detectLocalSubnet() ?: "10.10.0"
                runOnUiThread {
                    overlaySubtitle.text = tr("scanning_range", subnet, subnet)
                }

                for (i in 1..254) {
                    val host = "$subnet.$i"
                    executor.execute {
                        if (found.get()) return@execute
                        if (checkPortOpen(host, 8765, 450)) {
                            if (found.compareAndSet(false, true)) {
                                prefs.edit().putString("saved_ip", host).commit()
                                val name = fetchRobotName(host)
                                runOnUiThread {
                                    isScanning.set(false)
                                    onRobotFound(host, name)
                                }
                                executor.shutdownNow()
                            }
                        }
                    }
                }

                executor.shutdown()
                var waited = 0
                while (!executor.isTerminated && waited < 5500 && !found.get()) {
                    Thread.sleep(150)
                    waited += 150
                }

                if (!found.get()) {
                    runOnUiThread {
                        isScanning.set(false)
                        progressBar.visibility = View.GONE
                        overlayTitle.text = tr("not_found")
                        overlaySubtitle.text = tr("check_wifi")
                        retryButton.visibility = View.VISIBLE
                        manualButton.visibility = View.VISIBLE
                    }
                }
            } catch (_: Exception) {
                isScanning.set(false)
            } finally {
                isScanning.set(false)
            }
        }.start()
    }

    private fun onRobotFound(ip: String, detectedName: String?) {
        val finalName = if (!detectedName.isNullOrBlank()) detectedName else prefs.getString("robot_name", "Redmond RV-R670S") ?: "Redmond RV-R670S"
        prefs.edit().putString("saved_ip", ip).putString("robot_name", finalName).commit()

        titleText.text = finalName
        statusText.text = "$ip:8765"

        val savedPass = prefs.getString("saved_pass", "") ?: ""
        if (savedPass.isBlank()) {
            overlayLayout.visibility = View.GONE
            showPasswordPrompt(ip, finalName)
        } else {
            overlayLayout.visibility = View.GONE
            webView.loadUrl("http://$ip:8765/")
        }
    }

    private fun showPasswordPrompt(ip: String, robotName: String) {
        val passInput = EditText(this).apply {
            hint = tr("pwd_hint")
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#777777"))
            setBackgroundColor(Color.parseColor("#181818"))
            setPadding(32, 28, 32, 28)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0A0A"))
            setPadding(56, 32, 56, 16)
            addView(passInput)
        }

        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle(tr("found_title", robotName, ip))
            .setMessage(tr("save_pwd_msg"))
            .setView(container)
            .setPositiveButton(tr("connect")) { _, _ ->
                val pwd = passInput.text.toString().trim()
                if (pwd.isNotEmpty()) prefs.edit().putString("saved_pass", pwd).commit()
                webView.loadUrl("http://$ip:8765/")
            }
            .setNegativeButton(tr("later"), null)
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
            text = tr("enter_addr")
            setTextColor(Color.parseColor("#9AA0A6"))
            textSize = 12f
            setPadding(0, 0, 0, 12)
        }

        val ipInput = EditText(this).apply {
            hint = tr("addr_hint")
            setText(prefs.getString("saved_ip", ""))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#666666"))
            setBackgroundColor(Color.parseColor("#161616"))
            setPadding(28, 24, 28, 24)
        }

        val passLabel = TextView(this).apply {
            text = tr("access_pwd")
            setTextColor(Color.parseColor("#9AA0A6"))
            textSize = 12f
            setPadding(0, 24, 0, 12)
        }

        val passInput = EditText(this).apply {
            hint = tr("web_pwd_hint")
            setText(prefs.getString("saved_pass", ""))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#666666"))
            setBackgroundColor(Color.parseColor("#161616"))
            setPadding(28, 24, 28, 24)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        val localScanBtn = TextView(this).apply {
            text = tr("local_scan")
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
            .setTitle(tr("conn_title"))
            .setView(container)
            .setPositiveButton(tr("save")) { _, _ ->
                val rawAddr = ipInput.text.toString().trim().trimEnd('/')
                val newPass = passInput.text.toString().trim()
                prefs.edit().putString("saved_ip", rawAddr).putString("saved_pass", newPass).commit()
                if (rawAddr.isNotEmpty()) {
                    statusText.text = rawAddr.removePrefix("https://").removePrefix("http://")
                    titleText.text = prefs.getString("robot_name", "Redmond RV-R670S")
                    overlayLayout.visibility = View.GONE
                    webView.loadUrl(buildTargetUrl(rawAddr))
                }
            }
            .setNegativeButton(tr("cancel"), null)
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
        val isDark = if (darkWebMode) "1" else "0"
        val js = """
            (function(){
                const isDark = '$isDark' === '1';
                window._zigmaDark = isDark;
                const html = document.documentElement;
                const body = document.body;
                if (html) {
                    html.style.setProperty('max-width', '100vw', 'important');
                    html.style.setProperty('overflow-x', 'clip', 'important');
                    html.style.removeProperty('filter');
                    html.style.setProperty('background-color', isDark ? '#000000' : '#ffffff', 'important');
                }
                if (body) {
                    body.style.setProperty('max-width', '100vw', 'important');
                    body.style.removeProperty('overflow-x');
                    body.style.setProperty('margin', '0', 'important');
                    body.style.removeProperty('filter');
                    body.style.setProperty('background-color', isDark ? '#000000' : '#ffffff', 'important');
                }
                Array.from(document.body ? document.body.children : []).forEach(box => {
                    if (box.matches('script, style')) return;
                    if (isDark) {
                        box.style.setProperty('background-color', '#ffffff', 'important');
                        box.style.setProperty('filter', 'invert(1) hue-rotate(180deg)', 'important');
                    } else {
                        box.style.removeProperty('background-color');
                        box.style.removeProperty('filter');
                    }
                });
                document.querySelectorAll('img, canvas, svg').forEach(media => {
                    if (isDark) {
                        media.style.setProperty('filter', 'invert(1) hue-rotate(180deg)', 'important');
                    } else {
                        media.style.removeProperty('filter');
                    }
                });

                const applyMobileLayout = () => {
                    const isNarrow = window.innerWidth < 520;
                    const h1 = document.querySelector('main h1');
                    if (h1) {
                        if (isNarrow) h1.style.setProperty('font-size', '22px', 'important');
                        else h1.style.removeProperty('font-size');
                        let box = h1.parentElement;
                        for (let i = 0; i < 4 && box; i++) {
                            if (box.tagName === 'MAIN' || box.classList.contains('control-layout')) break;
                            box.style.setProperty('display', 'flex', 'important');
                            box.style.setProperty('flex-direction', 'column', 'important');
                            box.style.setProperty('align-items', 'flex-start', 'important');
                            box.style.setProperty('gap', '6px', 'important');
                            box.style.setProperty('width', '100%', 'important');
                            box = box.parentElement;
                        }
                    }
                    document.querySelectorAll('div, header, section').forEach(row => {
                        const txt = (row.innerText || '');
                        if ((txt.includes('Мой дом') || txt.includes('My home') || txt.includes('Mi casa') || txt.includes('Ma maison')) && txt.length < 90 && row.children.length >= 2) {
                            row.style.setProperty('display', 'flex', 'important');
                            row.style.setProperty('flex-wrap', 'nowrap', 'important');
                            row.style.setProperty('align-items', 'center', 'important');
                            row.style.setProperty('justify-content', 'space-between', 'important');
                            row.style.setProperty('gap', '4px', 'important');
                            row.querySelectorAll('*').forEach(c => {
                                c.style.setProperty('white-space', 'nowrap', 'important');
                                if (isNarrow) c.style.setProperty('font-size', '9.5px', 'important');
                            });
                        }
                    });
                    document.querySelectorAll('nav a, nav button, footer a, footer button').forEach(tab => {
                        if (isNarrow) {
                            tab.style.setProperty('font-size', '10px', 'important');
                            tab.style.setProperty('padding', '4px 1px', 'important');
                        } else {
                            tab.style.removeProperty('font-size');
                            tab.style.removeProperty('padding');
                        }
                    });
                    
                    const firstStat = document.querySelector('.stat');
                    if (firstStat && firstStat.parentElement) {
                        const statsGrid = firstStat.parentElement;
                        statsGrid.style.setProperty('display', 'grid', 'important');
                        statsGrid.style.setProperty('grid-template-columns', 'repeat(2, minmax(0, 1fr))', 'important');
                        statsGrid.style.setProperty('gap', '8px', 'important');
                    }

                    const layout = document.querySelector('.control-layout');
                    if (layout) {
                        layout.style.setProperty('display', 'flex', 'important');
                        layout.style.setProperty('flex-direction', 'column', 'important');
                        layout.style.setProperty('gap', '12px', 'important');

                        const rightCol = layout.querySelector('aside.right-column, .right-column');
                        if (rightCol) {
                            rightCol.style.setProperty('display', 'contents', 'important');
                        }

                        const robotCard = layout.querySelector('.robot-card');
                        if (robotCard) {
                            robotCard.style.setProperty('order', '1', 'important');
                            robotCard.style.setProperty('width', '100%', 'important');
                            robotCard.style.setProperty('max-width', '100%', 'important');
                            robotCard.style.setProperty('box-sizing', 'border-box', 'important');
                        }

                        const mapPanel = layout.querySelector('.map-panel');
                        if (mapPanel) {
                            mapPanel.style.setProperty('order', '2', 'important');
                            mapPanel.style.setProperty('width', '100%', 'important');
                            mapPanel.style.setProperty('max-width', '100%', 'important');
                            mapPanel.style.setProperty('box-sizing', 'border-box', 'important');
                        }

                        const nextRoutine = layout.querySelector('.next-routine');
                        if (nextRoutine) {
                            nextRoutine.style.setProperty('order', '3', 'important');
                            nextRoutine.style.setProperty('width', '100%', 'important');
                            nextRoutine.style.setProperty('max-width', '100%', 'important');
                            nextRoutine.style.setProperty('box-sizing', 'border-box', 'important');
                        }

                        const localNote = layout.querySelector('.local-note');
                        if (localNote) {
                            localNote.style.setProperty('order', '4', 'important');
                            localNote.style.setProperty('width', '100%', 'important');
                            localNote.style.setProperty('box-sizing', 'border-box', 'important');
                        }
                    }
                };

                window._applyMobileLayout = applyMobileLayout;
                applyMobileLayout();
            })();
        """.trimIndent()
        webView.evaluateJavascript(js, null)
    }

    private fun injectAutoLoginAndReadName() {
        val savedPass = prefs.getString("saved_pass", "") ?: ""
        val escapedPass = savedPass.replace("\\", "\\\\").replace("'", "\\'")
        val isDark = if (darkWebMode) "1" else "0"
        val js = """
            (function(){
                const pass = '$escapedPass';
                window._zigmaDark = '$isDark' === '1';

                const syncThemeAndLayout = () => {
                    const html = document.documentElement;
                    const body = document.body;
                    if (html) {
                        html.style.setProperty('max-width', '100vw', 'important');
                        html.style.setProperty('overflow-x', 'clip', 'important');
                        html.style.removeProperty('filter');
                        html.style.setProperty('background-color', window._zigmaDark ? '#000000' : '#ffffff', 'important');
                    }
                    if (body) {
                        body.style.setProperty('max-width', '100vw', 'important');
                        body.style.removeProperty('overflow-x');
                        body.style.setProperty('margin', '0', 'important');
                        body.style.removeProperty('filter');
                        body.style.setProperty('background-color', window._zigmaDark ? '#000000' : '#ffffff', 'important');
                    }
                    Array.from(document.body ? document.body.children : []).forEach(box => {
                        if (box.matches('script, style')) return;
                        if (window._zigmaDark) {
                            box.style.setProperty('background-color', '#ffffff', 'important');
                            box.style.setProperty('filter', 'invert(1) hue-rotate(180deg)', 'important');
                        } else {
                            box.style.removeProperty('background-color');
                            box.style.removeProperty('filter');
                        }
                    });
                    document.querySelectorAll('img, canvas, svg').forEach(media => {
                        if (window._zigmaDark) {
                            media.style.setProperty('filter', 'invert(1) hue-rotate(180deg)', 'important');
                        } else {
                            media.style.removeProperty('filter');
                        }
                    });
                    const mainEl = document.querySelector('main');
                    if (mainEl) {
                        mainEl.style.setProperty('padding-bottom', '116px', 'important');
                    }
                    if (typeof window._applyMobileLayout === 'function') {
                        window._applyMobileLayout();
                    }
                };

                const checkLinkState = () => {
                    const txt = (document.body ? document.body.innerText : '').toLowerCase();
                    if (!txt) return 'wait';
                    if (
                        txt.includes('нет свежих данных от агента') ||
                        txt.includes('no recent agent data') ||
                        txt.includes('отключено') ||
                        txt.includes('disconnected')
                    ) {
                        return 'offline';
                    }
                    if (
                        txt.includes('устаревшие данные') ||
                        txt.includes('stale data') ||
                        txt.includes('данные о состоянии устарели') ||
                        txt.includes('state is old')
                    ) {
                        return 'sleep';
                    }
                    if (
                        txt.includes('агент подключён') ||
                        txt.includes('agent connected') ||
                        txt.includes('локальный агент') ||
                        txt.includes('local agent') ||
                        txt.includes('на базе') ||
                        txt.includes('at the dock') ||
                        txt.includes('готов к запуску') ||
                        txt.includes('ready to start') ||
                        txt.includes('идёт уборка') ||
                        txt.includes('cleaning in progress')
                    ) {
                        return 'online';
                    }
                    return 'wait';
                };

                const tryAutoLogin = () => {
                    const dialog = document.getElementById('access-dialog');
                    const pwdInput = document.getElementById('access-key') || document.querySelector('input[type="password"]');
                    const form = document.getElementById('access-form');
                    if (pwdInput && pass.length > 0 && (!dialog || dialog.hasAttribute('open'))) {
                        if (pwdInput.value !== pass) {
                            pwdInput.value = pass;
                            pwdInput.dispatchEvent(new Event('input', { bubbles: true }));
                            pwdInput.dispatchEvent(new Event('change', { bubbles: true }));
                            setTimeout(() => {
                                if (form && typeof form.requestSubmit === 'function') {
                                    form.requestSubmit();
                                } else {
                                    const btn = (form || dialog || document).querySelector('button[type="submit"], button');
                                    if (btn) btn.click();
                                }
                            }, 150);
                        }
                    }
                    syncThemeAndLayout();
                    window._zigmaLinkState = checkLinkState();
                };

                tryAutoLogin();
                if (!window._accessWatcher) {
                    window._accessWatcher = setInterval(tryAutoLogin, 500);
                }
                return document.title || '';
            })();
        """.trimIndent()

        webView.evaluateJavascript(js) { rawTitle ->
            val clean = rawTitle?.trim('"')?.trim() ?: ""
            if (clean.isNotEmpty() && clean != "null" && !clean.contains("10.") && !clean.contains("192.")) {
                titleText.text = clean
                prefs.edit().putString("robot_name", clean).commit()
            }
        }

        if (statusPoller == null) {
            statusPoller = object : Runnable {
                override fun run() {
                    webView.evaluateJavascript("window._zigmaLinkState || 'wait'") { raw ->
                        val state = raw?.trim('"') ?: "wait"
                        val baseLabel = statusText.text.toString()
                            .substringAfter(" · ", statusText.text.toString())
                        when (state) {
                            "online" -> {
                                statusText.text = tr("st_online") + baseLabel
                                statusText.setTextColor(Color.parseColor("#4CAF50"))
                            }
                            "sleep" -> {
                                statusText.text = tr("st_sleep") + baseLabel
                                statusText.setTextColor(Color.parseColor("#FFB300"))
                            }
                            "offline" -> {
                                statusText.text = tr("st_offline") + baseLabel
                                statusText.setTextColor(Color.parseColor("#FF5252"))
                            }
                            else -> {
                                statusText.text = tr("st_wait") + baseLabel
                                statusText.setTextColor(Color.parseColor("#9AA0A6"))
                            }
                        }
                    }
                    statusHandler.postDelayed(this, 1000)
                }
            }
            statusHandler.postDelayed(statusPoller!!, 1000)
        }
    }

    private fun detectLocalSubnet(): String? {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                val addresses = iface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val addr = addresses.nextElement()
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val ip = addr.hostAddress ?: continue
                        if (ip.startsWith("192.168.") || ip.startsWith("10.") || ip.startsWith("172.")) {
                            val parts = ip.split(".")
                            if (parts.size == 4) {
                                val a = parts[0]
                                val b = parts[1]
                                val c = parts[2]
                                return "$a.$b.$c"
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {}
        return null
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

    private fun fetchRobotName(ip: String): String? {
        return try {
            val conn = URL("http://$ip:8765/").openConnection() as HttpURLConnection
            conn.connectTimeout = 500
            conn.readTimeout = 500
            val html = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val openTag = '<' + "title" + '>'
            val closeTag = '<' + "/title" + '>'
            val start = html.indexOf(openTag, ignoreCase = true)
            val end = html.indexOf(closeTag, ignoreCase = true)
            if (start != -1 && end > start) {
                html.substring(start + openTag.length, end).trim().ifBlank { null }
            } else null
        } catch (_: Exception) {
            null
        }
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onPause() {
        super.onPause()
        CookieManager.getInstance().flush()
    }
}
