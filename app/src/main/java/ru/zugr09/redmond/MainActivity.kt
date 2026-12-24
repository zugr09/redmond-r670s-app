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
import android.webkit.HttpAuthHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceResponse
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
                "proxy_auth_title" -> "Авторизация прокси"
                "proxy_user" -> "Логин"
                "proxy_pass" -> "Пароль"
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
                "proxy_auth_title" -> "Autenticación proxy"
                "proxy_user" -> "Usuario"
                "proxy_pass" -> "Contraseña"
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
                "proxy_auth_title" -> "Authentification proxy"
                "proxy_user" -> "Identifiant"
                "proxy_pass" -> "Mot de passe"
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
                "proxy_auth_title" -> "Proxy authentication"
                "proxy_user" -> "Username"
                "proxy_pass" -> "Password"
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
                webView.reload()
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
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val url = request?.url?.toString() ?: return null
                    if (url.endsWith("/style.css") || url.contains("/style.css?")) {
                        return try {
                            val conn = URL(url).openConnection() as HttpURLConnection
                            conn.connectTimeout = 3000
                            conn.readTimeout = 3000
                            val origCss = conn.inputStream.bufferedReader().use { it.readText() }
                            conn.disconnect()
                            val combined = origCss + "\n\n" + buildMobileCss()
                            WebResourceResponse(
                                "text/css",
                                "UTF-8",
                                combined.byteInputStream(Charsets.UTF_8)
                            )
                        } catch (_: Exception) {
                            null
                        }
                    }
                    return super.shouldInterceptRequest(view, request)
                }

                override fun onPageCommitVisible(view: WebView?, url: String?) {
                    super.onPageCommitVisible(view, url)
                    applyNativeStyle()
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    applyNativeStyle()
                    injectAutoLoginAndReadName()
                }

                override fun onReceivedHttpAuthRequest(
                    view: WebView?,
                    handler: HttpAuthHandler?,
                    host: String?,
                    realm: String?
                ) {
                    if (handler == null) return
                    val savedProxyUser = prefs.getString("proxy_user", "") ?: ""
                    val savedProxyPass = prefs.getString("proxy_pass", "") ?: ""
                    if (savedProxyUser.isNotEmpty() && savedProxyPass.isNotEmpty() && handler.useHttpAuthUsernamePassword()) {
                        handler.proceed(savedProxyUser, savedProxyPass)
                        return
                    }
                    runOnUiThread {
                        val userInput = EditText(this@MainActivity).apply {
                            hint = tr("proxy_user")
                            setText(savedProxyUser)
                            setTextColor(Color.WHITE)
                            setHintTextColor(Color.parseColor("#777777"))
                            setBackgroundColor(Color.parseColor("#181818"))
                            setPadding(28, 24, 28, 24)
                        }
                        val passInput = EditText(this@MainActivity).apply {
                            hint = tr("proxy_pass")
                            setText(savedProxyPass)
                            setTextColor(Color.WHITE)
                            setHintTextColor(Color.parseColor("#777777"))
                            setBackgroundColor(Color.parseColor("#181818"))
                            setPadding(28, 24, 28, 24)
                            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                            val lp = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                            lp.topMargin = 16
                            layoutParams = lp
                        }
                        val box = LinearLayout(this@MainActivity).apply {
                            orientation = LinearLayout.VERTICAL
                            setBackgroundColor(Color.parseColor("#0A0A0A"))
                            setPadding(48, 28, 48, 16)
                            addView(userInput)
                            addView(passInput)
                        }
                        AlertDialog.Builder(this@MainActivity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(tr("proxy_auth_title"))
                            .setView(box)
                            .setPositiveButton(tr("connect")) { _, _ ->
                                val u = userInput.text.toString().trim()
                                val p = passInput.text.toString().trim()
                                prefs.edit().putString("proxy_user", u).putString("proxy_pass", p).commit()
                                handler.proceed(u, p)
                            }
                            .setNegativeButton(tr("cancel")) { _, _ -> handler.cancel() }
                            .setOnCancelListener { handler.cancel() }
                            .show()
                    }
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

    private fun buildMobileCss(): String {
        val oledCss = if (darkWebMode) """
            :root {
                color-scheme: only light !important;
                --paper: #000000 !important;
                --white: #0c0d0c !important;
                --ink: #e8eaed !important;
                --muted: #9aa0a6 !important;
                --green: #4caf50 !important;
                --soft-green: #142416 !important;
                --line: #222624 !important;
                --shadow: none !important;
            }
            html, html body, html body main, html body .page, html body .map-stage, html body .map-empty {
                background-color: #000000 !important;
                background: #000000 !important;
                color: #e8eaed !important;
            }
            html body .sidebar {
                background: rgba(10, 12, 11, 0.96) !important;
                border-top: 1px solid #222624 !important;
            }
            html body .nav-item {
                color: #9aa0a6 !important;
            }
            html body .nav-item.active {
                background: #172b1b !important;
                color: #4caf50 !important;
            }
            html body .stats-row, html body .map-panel, html body .robot-card,
            html body .settings-card, html body .schedule-row, html body .activity-list,
            html body .saved-map-card, html body .external-cron-entry, html body dialog {
                background: #0c0d0c !important;
                border-color: #222624 !important;
                color: #e8eaed !important;
            }
            html body .next-routine, html body .schedule-banner, html body .robot-summary,
            html body .recent-event, html body .secondary-controls button, html body .stat-icon,
            html body .tiny-badge, html body .mode-badge, html body .saved-map-preview,
            html body .cron-details pre, html body .room-chip {
                background: #141715 !important;
                border-color: #262b28 !important;
                color: #d2d7d3 !important;
            }
            html body .zoom-control button, html body .field input, html body .field select,
            html body #map-view, html body #zone-restriction, html body #voice-search,
            html body .day-picker button {
                background: #141715 !important;
                border-color: #2c322f !important;
                color: #e8eaed !important;
            }
            html body .map-instruction, html body #map-coordinates {
                background: rgba(18, 22, 20, 0.92) !important;
                border-color: #2c322f !important;
                color: #9aa0a6 !important;
            }
        """.trimIndent() else """
            :root {
                color-scheme: only light !important;
            }
        """.trimIndent()

        val css = """
            $oledCss

            html, html body {
                max-width: 100vw !important;
                overflow-x: clip !important;
                margin: 0 !important;
            }

            html body .topbar {
                height: auto !important;
                min-height: 36px !important;
                padding: 6px 0 !important;
                gap: 8px !important;
            }
            html body .topbar > *:not(.breadcrumb) {Ф
                display: none !important;
            }
            html body .breadcrumb {
                white-space: normal !important;
                line-height: 1.3 !important;
                width: 100% !important;
            }

            html body .page {
                padding-top: 14px !important;
            }
            html body .page-heading {
                flex-direction: column !important;
                align-items: flex-start !important;
                gap: 8px !important;
                margin-bottom: 14px !important;
            }
            html body .page-heading h1 {
                font-size: 24px !important;
                line-height: 1.2 !important;
                margin: 4px 0 !important;
                word-break: break-word !important;
            }
            html body .robot-summary {
                margin-top: 2px !important;
                white-space: normal !important;
                line-height: 1.3 !important;
                font-size: 11px !important;
                width: 100% !important;
            }

            html body .stats-row {
                display: grid !important;
                grid-template-columns: repeat(2, minmax(0, 1fr)) !important;
                margin-bottom: 14px !important;
            }
            html body .stat {
                min-height: 76px !important;
                padding: 12px 14px !important;
            }
            html body .stat-label {
                white-space: normal !important;
                line-height: 1.2 !important;
                font-size: 10px !important;
            }
            html body .stat-value {
                font-size: 21px !important;
            }

            html body .control-layout {
                display: flex !important;
                flex-direction: column !important;
                gap: 14px !important;
            }
            html body .control-layout > .right-column {
                display: contents !important;
            }
            html body .control-layout .robot-card {
                order: 1 !important;
                width: 100% !important;
            }
            html body .control-layout > .map-panel {
                order: 2 !important;
                width: 100% !important;
            }
            html body .control-layout > .right-column > .next-routine {
                order: 3 !important;
                width: 100% !important;
            }
            html body .control-layout > .right-column > .local-note {
                order: 4 !important;
                width: 100% !important;
            }

            @media (max-width: 700px) {
                :root { --mobile-nav-height: 112px !important; }
                html body .sidebar {
                    height: var(--mobile-nav-height) !important;
                    padding: 6px 8px !important;
                    z-index: 999 !important;
                }
                html body .sidebar nav {
                    display: grid !important;
                    grid-template-columns: repeat(3, minmax(0, 1fr)) !important;
                    gap: 4px !important;
                    width: 100% !important;
                }
                html body .sidebar .nav-item {
                    width: 100% !important;
                    min-height: 46px !important;
                    padding: 4px 4px !important;
                    font-size: 10.5px !important;
                    line-height: 1.15 !important;
                    white-space: normal !important;
                    text-align: center !important;
                    justify-content: center !important;
                }
                html body main {
                    padding: 0 14px 130px 14px !important;
                }
            }
        """.trimIndent()

        return css
    }

    private fun applyNativeStyle() {
        webView.evaluateJavascript(
            "(function(){ let m=document.querySelector('meta[name=\"color-scheme\"]'); if(!m){m=document.createElement('meta');m.name='color-scheme';(document.head||document.documentElement).appendChild(m);} m.content='only light'; })();",
            null
        )
    }
 
    private fun injectAutoLoginAndReadName() {
        applyNativeStyle()
        val savedPass = prefs.getString("saved_pass", "") ?: ""
        val escapedPass = savedPass.replace("\\", "\\\\").replace("'", "\\'")
        val sysLang = Locale.getDefault().language.lowercase()
        val targetLang = if (sysLang in listOf("ru", "en", "es", "de")) sysLang else "en"

        val js = """
            (function(){
                const pass = '$escapedPass';
                const targetLang = '$targetLang';

                // Автовыбор языка по ключу zigma-language из i18n.js
                try {
                    const currentLang = localStorage.getItem('zigma-language');
                    if (!currentLang && targetLang !== 'en') {
                        localStorage.setItem('zigma-language', targetLang);
                        location.reload();
                        return '';
                    }
                } catch (e) {}

                const checkLinkState = () => {
                    const pill = document.querySelector('.status-pill, .agent-status, [data-i18n*="agent"], [data-i18n*="status"]');
                    const pillTxt = (pill ? pill.innerText : '').toLowerCase();
                    const txt = (pillTxt + ' ' + (document.body ? document.body.innerText : '')).toLowerCase();
                    if (!txt.trim()) return 'wait';
                    if (
                        txt.includes('нет свежих данных') ||
                        txt.includes('no recent agent data') ||
                        txt.includes('отключен') ||
                        txt.includes('офлайн') ||
                        txt.includes('offline') ||
                        txt.includes('disconnected') ||
                        txt.includes('не в сети')
                    ) {
                        return 'offline';
                    }
                    if (
                        txt.includes('устаревш') ||
                        txt.includes('stale data') ||
                        txt.includes('state is old') ||
                        txt.includes('кэширован') ||
                        txt.includes('cached')
                    ) {
                        return 'sleep';
                    }
                    if (
                        txt.includes('онлайн') ||
                        txt.includes('online') ||
                        txt.includes('подключ') ||
                        txt.includes('connected') ||
                        txt.includes('локальный агент') ||
                        txt.includes('локальный клиент') ||
                        txt.includes('local agent') ||
                        txt.includes('local client') ||
                        txt.includes('на базе') ||
                        txt.includes('at the dock') ||
                        txt.includes('готов') ||
                        txt.includes('ready') ||
                        txt.includes('уборка') ||
                        txt.includes('cleaning') ||
                        document.querySelector('.stats-row .stat-value')
                    ) {
                        return 'online';
                    }
                    return 'wait';
                };

                window._zigmaTick = () => {
                    const st = document.getElementById('zigma-mobile-style');
                    if (!st) {
                        window._needStyleReinject = true;
                    } else if (document.body && st.parentNode !== document.body) {
                        document.body.appendChild(st);
                    }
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
                    window._zigmaLinkState = checkLinkState();
                };

                window._zigmaTick();
                if (!window._accessWatcher) {
                    window._accessWatcher = setInterval(window._zigmaTick, 1000);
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

        startStatusPoller()
    }

    private fun startStatusPoller() {
        if (statusPoller != null) return
        statusPoller = object : Runnable {
            override fun run() {
                webView.evaluateJavascript("window._needStyleReinject ? 'reinject' : (window._zigmaLinkState || 'wait')") { raw ->
                    val state = raw?.trim('"') ?: "wait"
                    if (state == "reinject") {
                        webView.evaluateJavascript("window._needStyleReinject = false;", null)
                        applyNativeStyle()
                        return@evaluateJavascript
                    }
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

    private fun stopStatusPoller() {
        statusPoller?.let { statusHandler.removeCallbacks(it) }
        statusPoller = null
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

    override fun onResume() {
        super.onResume()
        webView.onResume()
        webView.evaluateJavascript(
            "if (!window._accessWatcher && window._zigmaTick) { window._accessWatcher = setInterval(window._zigmaTick, 1000); }",
            null
        )
        if (prefs.getString("saved_ip", null) != null) {
            startStatusPoller()
        }
    }

    override fun onPause() {
        super.onPause()
        stopStatusPoller()
        webView.evaluateJavascript(
            "if (window._accessWatcher) { clearInterval(window._accessWatcher); window._accessWatcher = null; }",
            null
        )
        webView.onPause()
        CookieManager.getInstance().flush()
    }
}
