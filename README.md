# Zigma Spark Free — Android App (OLED)

<p>
  <a href="https://github.com/zugr09/zigma-spark-free-app/releases/latest">
    <img src="https://img.shields.io/github/v/release/zugr09/zigma-spark-free-app?style=flat-square&color=success" alt="Release">
  </a>
  <a href="https://github.com/zugr09/zigma-spark-free-app/releases">
    <img src="https://img.shields.io/github/downloads/zugr09/zigma-spark-free-app/total?style=flat-square&color=blue" alt="Downloads">
  </a>
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Theme-OLED%20%23000000-000000?style=flat-square" alt="OLED">
</p>


Удобный нативный Android-клиент для локального и удалённого управления роботами-пылесосами на открытой прошивке [Zigma-Spark-980-Free](https://github.com/bultza/zigma-spark-980-free) (**Redmond RV-R670S**, **Zigma Spark 980**, **OKAMI U100 Plus**, **RoboJet X-One** и совместимые модели).

---

### ✨ Основные возможности

* 🔍 **Автопоиск в локальной сети:** сам находит пылесос по Wi-Fi (порт `8765`), а также поддерживает работу через внешний домен (KeenDNS / HTTPS) и прокси с HTTP-авторизацией.
* 🌑 **Настоящая тёмная OLED-тема (`#000000`):** глубокий чёрный фон для экономии батареи и комфортного использования ночью + мгновенное переключение на светлую тему в один тап.
* 📱 **Адаптивная мобильная вёрстка:** перестраивает интерфейс под управление одной рукой (компактная сводка показателей 2×2 → блок управления → карта уборки → расписание, нижнее меню в 2 ряда по 3 кнопки без наложений).
* 🚦 **Живой 3-цветный индикатор связи в шапке:** в реальном времени показывает состояние пылесоса (`● На связи` / `● Сон` / `● Нет связи`).
* 🔐 **Снайперский автологин и мультиязычность:** запоминает ключ доступа, автоматически проходит авторизацию без постоянного ввода пароля и подстраивает язык интерфейса под смартфон (RU / EN / ES / FR).

---

### 📥 Установка

1. Перейдите в раздел **[Releases](../../releases)** справа и скачайте актуальный файл **`zigma-spark-free-app.apk`**.
2. Установите APK на смартфон (разрешите установку из неизвестных источников при необходимости).
3. При первом запуске разрешите приложению доступ к локальной сети (особенно важно для Xiaomi / MIUI), дождитесь обнаружения робота и введите ключ доступа от веб-интерфейса.

---

### 💡 Полезно знать перед первым запуском

* **Как читать индикатор в шапке:**
  * 🟢 **`● На связи`** — пылесос активен, идёт живая телеметрия и управление.
  * 🟡 **`● Сон`** — пылесос стоит на базе и перешёл в энергосберегающий кэш.
  * 🔴 **`● Нет связи`** — пропал Wi-Fi или нет свежих данных от агента.
* **Как разбудить робота:** во время сна на базе робот реагирует на команду запуска уборки (кнопка **«Начать уборку»**). Нажмите её — через пару секунд контроллер проснётся, подгрузит свежие данные и статус в шапке сменится на зелёный **`● На связи`** (после этого уборку можно сразу остановить или вернуть робота на базу).

---

---

<table>
  <tr>
    <td align="center"><img width="260" alt="Скриншот 1" src="https://github.com/user-attachments/assets/4abcbd85-fc1e-4e12-b7cf-bbb61cca325f" /></td>
    <td align="center"><img width="260" alt="Скриншот 2" src="https://github.com/user-attachments/assets/1cd65a3e-13c8-4025-b26c-2583baa3ad19" /></td>
    <td align="center"><img width="260" alt="Скриншот 3" src="https://github.com/user-attachments/assets/3a459609-d00f-4440-b9ad-abef3714bb41" /></td>
  </tr>
  <tr>
    <td align="center"><img width="260" alt="Скриншот 4" src="https://github.com/user-attachments/assets/c45302f5-2072-47e4-85a1-a3a85adfe7d4" /></td>
    <td align="center"><img width="260" alt="Скриншот 5" src="https://github.com/user-attachments/assets/4710a572-e812-4c40-897d-55037c114d0b" /></td>
    <td align="center"><img width="260" alt="Скриншот 6" src="https://github.com/user-attachments/assets/8a99e890-6731-40fc-981e-b81d682f74f5" /></td>
  </tr>
</table>


*Сделано для сообщества владельцев роботов на прошивке [Zigma Free](https://github.com/bultza/zigma-spark-980-free).*


---

# Zigma Spark Free — Android App (OLED)

A convenient native Android client for local and remote control of robot vacuums running the open-source [Zigma-Spark-980-Free](https://github.com/bultza/zigma-spark-980-free) firmware (**Redmond RV-R670S**, **Zigma Spark 980**, **OKAMI U100 Plus**, **RoboJet X-One**, and compatible models).

---

### ✨ Key Features

* 🔍 **Local Network Auto-Discovery:** automatically finds your robot vacuum over Wi-Fi (port `8765`), and also supports external domains (KeenDNS / HTTPS) and reverse proxies with HTTP Basic Auth.
* 🌑 **True Pitch-Black OLED Theme (`#000000`):** deep black background to save battery and prevent eye strain at night, plus an instant one-tap toggle to Light mode.
* 📱 **Mobile-First Responsive Layout:** adapts the interface for comfortable one-handed use (compact 2×2 status summary → control card → cleaning map → schedule, and a 3×2 bottom navigation bar with zero overlap).
* 🚦 **Live 3-Color Status Indicator:** shows the robot's real-time connection state right in the top bar (`● Online` / `● Sleep` / `● Offline`).
* 🔐 **Sniper Auto-Login & Multi-Language Support:** remembers your access key, signs in automatically without repeated password prompts, and matches your phone's system language (EN / RU / ES / FR).

---

### 📥 Installation

1. Go to the **[Releases](../../releases)** section on the right and download the latest **`zigma-spark-free-app.apk`**.
2. Install the APK on your Android smartphone (allow installation from unknown sources if prompted).
3. On first launch, grant local network access (especially important on Xiaomi / MIUI), wait for the robot to be discovered, and enter your web interface access key.

---

### 💡 Good to Know Before First Launch

* **How to read the top bar status indicator:**
  * 🟢 **`● Online`** — the robot is awake with active live telemetry and controls.
  * 🟡 **`● Sleep`** — the robot is docked in energy-saving cached mode.
  * 🔴 **`● Offline`** — Wi-Fi is disconnected or there is no fresh data from the agent.
* **How to wake up the robot:** while sleeping on the dock, the robot responds to a cleaning start command (the **"Start cleaning"** button). Tap it — within a couple of seconds, the controller will wake up, load fresh telemetry, and the top status will turn green **`● Online`** (after that, you can immediately pause or send the robot back to the dock).

---
*Made for the community of robot vacuum owners running [Zigma Free](https://github.com/bultza/zigma-spark-980-free) firmware.*

