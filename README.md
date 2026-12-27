# UI-тесты Books to Scrape и Wikipedia

Проект проверяет каталог книг в Chrome и официальное приложение Wikipedia на Android. Веб-тесты можно запускать отдельно, без Android SDK и Appium.

| Набор | Проверенное окружение | Результат |
|---|---|---|
| Web | Windows 11, Chrome 159.0.8154.113, ChromeDriver 159.0.8154.112, headless | 6 из 6 |
| Mobile | Android 13 (API 33, x86_64, en-US), Wikipedia 2.7.50529, Appium 3.9.1, UiAutomator2 6.9.3 | 4 из 4 |

Прогоны выполнены с Temurin JDK 21.0.13 и Maven 3.9.11. Для мобильного окружения использовались Android Emulator 37.3.10, Platform-Tools 37.0.3, Build-Tools 35.0.0 и Node.js 24.24.0.

[Отчёт TestNG за 27 декабря 2026 года](docs/report.html) содержит результаты общего запуска с профилем `all`. Все 10 проверок прошли без повторов и пропусков. Чтобы посмотреть отчёт из GitHub, скачайте HTML-файл и откройте его в браузере.

## Быстрый запуск

Понадобятся JDK 17 или 21, Chrome и доступ в интернет. Переменная `JAVA_HOME` должна указывать на JDK. Maven Wrapper скачает Maven 3.9.11, затем Maven получит зависимости из Maven Central. Selenium Manager подберёт ChromeDriver.

В PowerShell из корня проекта выполните нужную команду.

| Что запустить | Команда |
|---|---|
| Каталог в фоновом Chrome | `.\mvnw.cmd test` |
| Каталог с окном браузера | `.\mvnw.cmd test "-Dweb.headless=false"` |
| Только Wikipedia после настройки Android | `.\mvnw.cmd test -Pmobile` |
| Обе группы | `.\mvnw.cmd test -Pall` |

В Linux и macOS замените `.\mvnw.cmd` на `sh ./mvnw`. Если уже установлен Maven 3.9, можно использовать `mvn`.

## Что проверяем

### [Books to Scrape](https://books.toscrape.com/)

| Сценарий | Ожидаемый результат |
|---|---|
| Открыть каталог | На первой странице 20 разных книг с названиями, всего 1000 книг. |
| Выбрать раздел в боковом меню | В Travel видны 11 книг, включая *It's Only the Himalayas*. В Poetry видны 19 книг, включая *A Light in the Attic*. Это два запуска одного теста через TestNG DataProvider. |
| Перейти на вторую страницу и вернуться | Страница и подборка меняются, при возврате восстанавливается первоначальный порядок. |
| Открыть первую книгу | Полное название и цена совпадают с каталогом. Совпадают код UPC и остаток в 22 экземпляра. |
| Перейти по ссылке категории из карточки | Открывается Poetry, в списке есть выбранная книга. |

### Wikipedia для Android

| Сценарий | Ожидаемый результат |
|---|---|
| Перейти из Explore в Saved и обратно | Виден заголовок Saved и фильтр списков. После возврата выбрана вкладка Explore и доступен поиск. |
| Открыть настройки языков Wikipedia | Первый язык в списке — English. |
| Найти Earth и очистить запрос | В выдаче есть точное совпадение, строка и результаты очищаются. |
| Найти и открыть Mars | Заголовок самой статьи совпадает с выбранным результатом. |

## Настройка Android

1. Установите [Android Studio](https://developer.android.com/studio) и через SDK Manager добавьте Android SDK Platform-Tools, Build-Tools и Android Emulator. В Device Manager создайте тестовый эмулятор с Android 13 (API 33, x86_64). Запустите его, выберите **English (United States)** и проверьте доступ в интернет. Используйте отдельное устройство без личных аккаунтов.
2. Установите [Node.js 24 LTS](https://nodejs.org/) с npm. Укажите путь к своему SDK. Команды ниже задают переменные только для текущего окна PowerShell.

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path = "$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:Path"
java -version
node -v
adb devices
```

3. Установите на эмулятор [Wikipedia 2.7.50529](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-2.7.50529-r-2025-04-21.apk) из архива Wikimedia. Пример рассчитан на устройство `emulator-5554` из вывода `adb devices`. Для другой версии приложения могут отличаться экран приветствия и локаторы.

```powershell
$url = "https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-2.7.50529-r-2025-04-21.apk"
Invoke-WebRequest -Uri $url -OutFile "$env:TEMP\wikipedia-50529.apk"
adb -s emulator-5554 install -r "$env:TEMP\wikipedia-50529.apk"
```

4. Запустите [Appium](https://appium.io/docs/en/latest/quickstart/uiauto2-driver/) с драйвером UiAutomator2 в этом же окне. Первые две команды нужны при установке.

```powershell
npm.cmd install -g appium@3.9.1
appium.cmd driver install --source=npm appium-uiautomator2-driver@6.9.3
appium.cmd --address 127.0.0.1 --port 4723
```

5. Оставьте сервер и эмулятор запущенными. Во втором окне PowerShell из каталога проекта выполните `.\mvnw.cmd test -Pmobile`. Для другого серийного номера передайте, например, `"-Dandroid.udid=emulator-5556"`. После завершения сервер можно остановить сочетанием Ctrl+C.

Тесты работают с уже установленным приложением. При первом запуске они пропускают вводный экран. Параметр `noReset=true` сохраняет данные приложения между сеансами, в том числе историю поиска.

## Параметры и структура

Значения по умолчанию находятся в [config.properties](src/test/resources/config.properties). Параметры `-D` имеют приоритет. Например, для медленного соединения используйте `.\mvnw.cmd test -Pmobile "-Dmobile.timeout=45"`.

| Параметр | Назначение |
|---|---|
| `web.url`, `web.headless` | Адрес каталога и фоновый режим Chrome |
| `web.timeout`, `mobile.timeout` | Время явного ожидания элемента в секундах |
| `appium.url`, `android.udid` | Адрес сервера Appium и идентификатор устройства |
| `android.package`, `android.activity` | Пакет приложения и стартовая Activity |
| `webdriver.chrome.driver` | Необязательный путь к совместимому локальному ChromeDriver |

В [src/test/java/ru/mifi/qa](src/test/java/ru/mifi/qa) находятся классы страниц и экранов (`pages/web`, `pages/mobile`), сценарии TestNG (`tests/web`, `tests/mobile`) и общие настройки, ожидания и диагностика (`support`). Версии Selenium 4.39.0, Appium Java Client 10.0.0 и TestNG 7.11.0 зафиксированы в [pom.xml](pom.xml). Для синхронизации используются явные ожидания WebDriverWait.

## Результаты и диагностика

После запуска откройте `target/surefire-reports/index.html`. Для пересылки подойдёт автономный `emailable-report.html` из той же папки. При падении теста сохраняется снимок в `target/failures`. Флаг `"-Ddebug.source=true"` дополнительно сохраняет разметку экрана. Отладочные файлы могут содержать данные устройства, поэтому каталог `target` исключён из Git.

- Если ChromeDriver не скачался автоматически, укажите путь через `"-Dwebdriver.chrome.driver=C:\tools\chromedriver.exe"`.
- При запуске Chrome 159 возможны предупреждения о версии CDP. Тесты работают через WebDriver и не используют Chrome DevTools Protocol.
- При ошибке подключения к Appium проверьте `http://127.0.0.1:4723/status` и статус `device` в `adb devices`.
- Если поиск не выдаёт статьи, проверьте интернет на самом эмуляторе и основной язык приложения.
