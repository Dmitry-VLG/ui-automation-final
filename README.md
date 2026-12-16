# Автотесты веб-каталога и Wikipedia для Android

Проект по тестированию пользовательских интерфейсов. Веб-часть проверяет публичный учебный каталог [Books to Scrape](https://books.toscrape.com/). Мобильная часть проверяет поиск и чтение в приложении [Wikipedia для Android](https://www.mediawiki.org/wiki/Wikimedia_Apps/Team/Android).

В проекте **6 веб-сценариев и 5 Android-сценариев**. С наборами данных `@DataProvider` полный запуск содержит **14 проверок**.

## Сценарии

| ID | Действие | Ожидаемый результат |
| --- | --- | --- |
| WEB-01 | Открыть главную страницу | Заголовок `All products`, 1 000 результатов и 20 карточек на первой странице, среди них `A Light in the Attic` |
| WEB-02 | Выбрать `Travel`, `Mystery` или `Poetry` в меню | Заголовок совпадает с категорией, а в выдаче есть книга из выбранной категории. Три набора данных |
| WEB-03 | Открыть карточку `A Light in the Attic` | Заголовок совпадает, видны цена `£51.77`, статус наличия, описание и правильный UPC |
| WEB-04 | Нажать `Next` | Показано `Page 2 of 50`, список книг обновился и начинается с `In Her Wake` |
| WEB-05 | Со второй страницы нажать `Previous` | Показано `Page 1 of 50`, восстановился исходный список книг, ссылки `Previous` больше нет |
| WEB-06 | Вернуться из карточки книги по ссылкам категории и `Home` | Ссылки открывают каталог `Travel` и главную страницу с их собственными заголовками и книгами |
| AND-01 | Открыть поиск с главного экрана | Открывается активное поле ввода |
| AND-02 | Ввести `Ada Lovelace` или `Marie Curie` | В поисковой выдаче отображается статья с точным заголовком. Два набора данных |
| AND-03 | Нажать результат `Ada Lovelace` | Открывается экран статьи с заголовком `Ada Lovelace` |
| AND-04 | Найти `Ada Lovelace`, очистить поле и ввести `Marie Curie` | После очистки поле пустое, а повторный поиск показывает требуемую статью |
| AND-05 | Открыть статью `Mars` и прокрутить её | Заголовок раздела `Natural history` появляется в видимой области статьи |

## Окружение

| Компонент | Версия или назначение                                                                                                                                  |
| --- |--------------------------------------------------------------------------------------------------------------------------------------------------------|
| JDK | 17+. Проект компилируется с `--release 17`                                                                                                             |
| Maven | 3.9.x. Загружает зависимости и запускает TestNG через Surefire                                                                                         |
| Selenium WebDriver | 4.28.1. `Chrome` по умолчанию, также настраивается `Edge`. Selenium Manager подбирает драйвер при первом запуске                                       |
| TestNG | 7.11.0. Наборы тестов, параметризация и проверки                                                                                                       |
| Node.js и npm | Node.js 22 LTS и установленный вместе с ним npm для Appium                                                                                             |
| Appium | Сервер 2.19.0, драйвер UiAutomator2 4.2.9, Java Client 9.4.0                                                                                           |
| Android | SDK с Platform-Tools и Build-Tools. Для эмулятора используется Android 14 (API 34), `Google APIs`, `x86_64` на ПК с процессором Intel или AMD          |
| Wikipedia | Пакет `org.wikipedia`, версия `50621-r-2026-11-30` из [официального архива Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/) |

Для первого запуска нужен доступ к Maven Central, а Selenium Manager должен иметь возможность скачать драйвер браузера. Веб-тестам нужен доступ к `books.toscrape.com`, мобильным тестам — к Wikipedia с самого устройства или эмулятора.

## Веб-тесты

1. Откройте терминал в папке с `pom.xml` и выполните команду.

   ```powershell
   mvn -Pweb test
   ```

   `mvn test` запускает тот же набор. По умолчанию браузер работает в фоновом режиме. Для запуска с видимым окном или в Microsoft Edge используйте параметры.

   ```powershell
   mvn -Pweb '-Dweb.headless=false' test
   mvn -Pweb '-Dweb.browser=edge' test
   ```

   Если драйвер уже скачан вручную, укажите путь к совместимому `chromedriver.exe` или `msedgedriver.exe` через `-Dweb.driverPath`.

## Мобильные тесты

1. Установите [Android Studio](https://developer.android.com/studio). В **SDK Manager** установите Android 14 (API 34), Android SDK Build-Tools, Android SDK Platform-Tools и Android Emulator. В **Device Manager** создайте и запустите виртуальное устройство `Pixel 6` с образом `Google APIs` для API 34. Для Windows используйте [инструкцию Android по ускорению эмулятора](https://developer.android.com/studio/run/emulator-acceleration). Подойдёт отдельное физическое устройство с включённой отладкой по USB. Для тестов установите на устройстве язык `English (United States)`.
2. В PowerShell укажите пути к JDK и SDK. Если программы установлены в другие папки, подставьте свои пути. Эти настройки действуют в текущем терминале.

   ```powershell
   $env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
   $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
   $env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:Path"
   adb devices -l
   ```

   Устройство должно иметь статус `device`. При подключении по USB подтвердите отладку на экране устройства.

3. Скачайте [официальный APK 50621](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50621-r-2026-11-30.apk) и сохраните его как `wikipedia.apk` в корне проекта. Установите APK на тестовое устройство. Если подключено несколько устройств, добавьте `-s <серийный-номер>` после `adb` в каждой команде.

   ```powershell
   adb install -r .\wikipedia.apk
   adb shell pm path org.wikipedia
   adb shell dumpsys package org.wikipedia | Select-String 'versionName='
   ```

4. В том же терминале установите и запустите Appium. Убедитесь, что после диагностики драйвера все обязательные зависимости готовы. Оставьте сервер работающим.

   ```powershell
   node -v
   npm.cmd -v
   npm.cmd install --global appium@2.19.0
   appium.cmd driver install uiautomator2@4.2.9
   appium.cmd driver doctor uiautomator2
   appium.cmd --address 127.0.0.1 --port 4723
   ```

5. Во втором терминале откройте корень проекта, проверьте готовность сервера и запустите тесты. Для одного подключённого устройства `mobile.udid` можно опустить. Для выбора устройства передайте точное значение из `adb devices -l`.

   ```powershell
   (Invoke-RestMethod 'http://127.0.0.1:4723/status').value.ready
   mvn -Pmobile test
   mvn -Pmobile '-Dmobile.udid=emulator-5554' test
   ```

   На Linux и macOS используйте `npm` и `appium` без `.cmd`. Укажите `JAVA_HOME`, `ANDROID_HOME` и добавьте `$ANDROID_HOME/platform-tools` в `PATH` по правилам своей оболочки.

   По умолчанию для изоляции сценариев Appium сбрасывает данные Wikipedia перед сеансом. Рекомендуется отдельный эмулятор или тестовое устройство. Если нужно оставить данные уже установленного приложения, передайте `-Dmobile.noReset=true`, оставив язык статей английским.

## Параметры запуска

Значения по умолчанию заданы в `src/test/resources/config.properties`. Параметры `-D` в командной строке имеют приоритет. В PowerShell удобно брать каждый параметр `-D` в одинарные кавычки.

| Параметр | По умолчанию | Назначение |
| --- | --- | --- |
| `web.baseUrl` | `https://books.toscrape.com/` | Полный URL главной страницы каталога |
| `web.browser` | `chrome` | `chrome` или `edge` |
| `web.headless` | `true` | `false` для видимого окна |
| `web.waitSeconds` / `web.pageLoadSeconds` | `15` / `45` | Тайм-ауты ожидания элементов и загрузки страницы |
| `web.driverPath` | Пусто | Путь к драйверу браузера, если он установлен вручную |
| `mobile.serverUrl` | `http://127.0.0.1:4723` | Адрес сервера Appium. Для сервера с собственным `--base-path` включите его в URL |
| `mobile.udid` / `mobile.deviceName` | Пусто / `Android` | Серийный номер из `adb devices -l` и имя устройства в capabilities |
| `mobile.apk` | Пусто | Путь к APK для установки приложением Appium при создании сессии. При пустом значении Wikipedia должна быть уже установлена |
| `mobile.appPackage` / `mobile.appActivity` | `org.wikipedia` / `org.wikipedia.main.MainActivity` | Пакет и точка входа приложения |
| `mobile.appWaitActivity` | `org.wikipedia.*` | Активности, допустимые при старте приложения, включая первый запуск |
| `mobile.noReset` / `mobile.waitSeconds` | `false` / `30` | Сохранение состояния приложения и тайм-аут для Android-элементов |

Пример передачи APK вместо предварительного `adb install`.

```powershell
mvn -Pmobile '-Dmobile.apk=C:\QA\wikipedia.apk' test
```

При готовом мобильном окружении оба набора последовательно запускаются командой `mvn -Pall test`. В IntelliJ IDEA импортируйте `pom.xml` как Maven-проект. Через TestNG можно запустить `web.xml`, `mobile.xml` или `all.xml` из `src/test/resources/suites/`. Параметры `-D` задаются в поле **VM options** конфигурации запуска TestNG.

## Структура проекта

| Путь | Содержимое |
| --- | --- |
| `src/test/java/ru/kobzev/qa/tests/web` | Сценарии каталога и проверки TestNG |
| `src/test/java/ru/kobzev/qa/tests/mobile` | Сценарии Wikipedia и проверки TestNG |
| `src/test/java/ru/kobzev/qa/pages/web` | Page Object каталога и карточки книги |
| `src/test/java/ru/kobzev/qa/pages/mobile` | Экраны главной страницы, поиска и статьи Wikipedia |
| `src/test/java/ru/kobzev/qa/support` | Создание и закрытие сессий, конфигурация, ожидания и диагностика |
| `src/test/resources` | Настройки и XML-наборы TestNG |
| `.github/workflows/ui-tests.yml` | Независимые задания для Selenium и Appium с выгрузкой отчётов |

В тестах находятся сценарии и утверждения, а в Page Object — локаторы и действия с интерфейсом. Для смены страниц, загрузки поисковой выдачи и появления элементов используются явные ожидания. Каждый метод получает отдельную сессию драйвера, которую `@AfterMethod` закрывает даже после падения проверки.

## Отчёты и диагностика

| Набор | Каталог отчёта после запуска | Число проверок при полном запуске |
| --- | --- | ---: |
| Веб | `target/reports/web/` | 8 |
| Android | `target/reports/mobile/` | 6 |
| Оба набора | `target/reports/all/` | 14 |

Для просмотра результатов откройте `testng-results.xml` или `emailable-report.html`. В файлах `TEST-*.xml` Surefire указывает имена тестов, их длительность и ошибки. Например, у веб-набора с восемью успешными проверками итоговая строка Surefire будет выглядеть так.

```text
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
```

Это пример формата. Подтверждение фактического результата — отчёт конкретного запуска. Если проверка падает после создания сессии, в папке `failures/` рядом с отчётом сохраняются `screen.png` и `page-source.txt`. Для мобильного теста `page-source.txt` содержит дерево элементов Android. При запуске через TestNG из IDE диагностика по умолчанию записывается в `target/reports/ide/failures/`.

| Симптом при запуске | Что проверить |
| --- | --- |
| Maven не загружает зависимости | Доступ к Maven Central и права записи в локальный кэш Maven |
| Браузер или драйвер не запускается | Установлен ли выбранный браузер, есть ли доступ для Selenium Manager, совпадает ли версия вручную заданного драйвера с браузером |
| Appium не отвечает | Ответ по `/status`, совпадение порта с `mobile.serverUrl`, наличие драйвера UiAutomator2 |
| Устройство не найдено | Статус `device` в `adb devices -l` и правильность `mobile.udid` |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Подпись установленного APK и подпись загружаемого APK должны совпадать. Используйте отдельный чистый эмулятор для сборки из официального архива |
| Поиск не находит статью | Доступ к `en.wikipedia.org` из браузера эмулятора, английский язык поиска и состояние экрана на скриншоте |

В GitHub Actions откройте **Actions → UI tests → нужный запуск → Artifacts**. `selenium-reports` содержит результаты веб-части, `appium-reports` — результаты мобильной части и журнал Appium. Конфигурация рассчитана на Chrome в Linux и Android 14 (API 34) с APK 50621. Edge доступен для самостоятельного запуска.

## Статус проверки

Локальная проверка на Windows 11 c JDK 17. В Chrome из терминала IntelliJ IDEA прошли все 8 веб-проверок. На эмуляторе Pixel 8a с Android 14 (API 34), Appium 2.19.0, UiAutomator2 4.2.9 и Wikipedia 50621 прошли все 6 мобильных проверок, включая прокрутку статьи Mars до раздела Natural history.

Общий прогон `-Pall` подтвердил результаты Android. Веб-часть этого прогона остановилась на запуске ChromeDriver из-за ограничений доступа в среде проверки. Результат веб-части подтверждён отдельным прогоном из IDE.
