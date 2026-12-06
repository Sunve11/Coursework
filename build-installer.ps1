# Сборка установщика Windows: jar (Maven) -> exe (jpackage).
#
#   .\build-installer.ps1              # собрать jar (с тестами) и установщик
#   .\build-installer.ps1 -SkipTests   # то же без запуска тестов
#   .\build-installer.ps1 -Portable    # дополнительно собрать portable-версию:
#                                     # папка dist\app-image\CarRent с CarRent.exe,
#                                     # запускается без установки и без прав администратора
#
# Результат: dist\installer\CarRent-<версия>.exe — установщик со встроенной JRE
# (Java на целевом компьютере не нужна). Установка требует прав администратора.
# Для работы приложению нужны PostgreSQL (например, контейнер carrental-db из
# docker-compose.yml) и свободный порт 8080.
#
# Требования: JDK с jpackage (проверено на JDK 25) и .NET SDK 6+.
# WiX Toolset 5 (он нужен jpackage на Windows) скачивается автоматически
# в папку .tools\wix проекта; системная установка не требуется.
param(
    [switch]$SkipTests,
    [switch]$Portable
)
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

# ---------- JDK с jpackage ----------
$jdk = $env:JAVA_HOME
if (-not $jdk -or -not (Test-Path "$jdk\bin\jpackage.exe")) {
    # java.home из свойств запущенной JVM: у Oracle JDK в PATH только javapath.
    # Берётся весь остаток строки: в пути есть пробел (C:\Program Files\...)
    $props = cmd /c "java -XshowSettings:properties -version 2>&1"
    $jdk = ($props | Select-String 'java.home\s*=\s*(.+)$').Matches[0].Groups[1].Value.Trim()
}
$jpackage = "$jdk\bin\jpackage.exe"
if (-not (Test-Path $jpackage)) { throw "jpackage.exe not found in $jdk" }

# ---------- 1. jar ----------
$mavenArgs = @('-B', 'package')
if ($SkipTests) { $mavenArgs += '-DskipTests' }
& "$root\mvnw.cmd" @mavenArgs
if ($LASTEXITCODE) { throw "Maven build failed" }
$jar = Get-ChildItem "$root\target" -Filter 'Coursework-*.jar' | Select-Object -First 1
if (-not $jar) { throw "jar not found in target\" }
# Версия из имени jar; суффикс -SNAPSHOT отбрасывается: jpackage требует числовой формат
$version = ($jar.Name -replace '^Coursework-(.+)\.jar$', '$1') -replace '-SNAPSHOT$', ''
Write-Host "jar: $($jar.FullName)  (version $version)"

# jpackage кладёт в образ всё содержимое папки --input, поэтому jar копируется отдельно
$inputDir = "$root\dist\input"
if (Test-Path $inputDir) { Remove-Item $inputDir -Recurse -Force }
New-Item -ItemType Directory -Force $inputDir | Out-Null
Copy-Item $jar.FullName $inputDir

# ---------- 2. WiX Toolset ----------
$wixDir = "$root\.tools\wix"
if (-not (Test-Path "$wixDir\wix.exe")) {
    Write-Host "Installing WiX Toolset 5.0.2 into .tools\wix ..."
    & dotnet tool install --tool-path $wixDir wix --version 5.0.2
    if ($LASTEXITCODE) { throw "dotnet tool install failed" }
}
# Расширение, которое jpackage передаёт компилятору WiX (-ext WixToolset.Util.wixext):
# jpackage запускает WiX из своей временной папки, поэтому расширение должно лежать
# в кэше профиля пользователя (~\.wix\extensions), а не в папке проекта
$utilExt = "$env:USERPROFILE\.wix\extensions\WixToolset.Util.wixext\5.0.2"
if (-not (Test-Path $utilExt)) {
    & "$wixDir\wix.exe" extension add -g WixToolset.Util.wixext/5.0.2
    if ($LASTEXITCODE) { throw "wix extension add failed" }
}
$env:PATH = "$wixDir;$env:PATH"

# ---------- 3. jpackage ----------
# Модули встроенной JRE: набор jpackage по умолчанию плюс jdk.crypto.ec. Без него
# в рантайме нет алгоритмов EC и TLS-соединение с SMTP Gmail (сертификат ECDSA)
# не устанавливается — письма подтверждения из установленного приложения не уходят.
$modules = 'java.base,java.compiler,java.datatransfer,java.xml,java.prefs,java.desktop,java.instrument,' +
    'java.logging,java.management,java.security.sasl,java.naming,java.rmi,java.management.rmi,java.net.http,' +
    'java.scripting,java.security.jgss,java.smartcardio,java.transaction.xa,java.sql,java.sql.rowset,' +
    'java.xml.crypto,jdk.accessibility,jdk.internal.jvmstat,jdk.attach,jdk.internal.opt,jdk.zipfs,jdk.compiler,' +
    'jdk.dynalink,jdk.httpserver,jdk.incubator.vector,jdk.internal.ed,jdk.internal.le,jdk.internal.md,jdk.jartool,' +
    'jdk.javadoc,jdk.management,jdk.management.agent,jdk.jconsole,jdk.jdwp.agent,jdk.jdi,jdk.jfr,jdk.jshell,' +
    'jdk.jsobject,jdk.management.jfr,jdk.net,jdk.nio.mapmode,jdk.sctp,jdk.security.auth,jdk.security.jgss,' +
    'jdk.unsupported,jdk.unsupported.desktop,jdk.xml.dom,jdk.crypto.ec'
$common = @(
    '--name', 'CarRent',
    '--app-version', $version,
    '--input', $inputDir,
    '--main-jar', $jar.Name,
    '--vendor', 'Coursework',
    '--description', 'CarRent - car rental service information system',
    # Консольное окно с логом приложения: видно, что сервер запущен,
    # закрытие окна останавливает приложение
    '--win-console',
    '--add-modules', $modules
)

$installerDir = "$root\dist\installer"
New-Item -ItemType Directory -Force $installerDir | Out-Null
# Предыдущий установщик создаётся с атрибутом «только чтение» — сносится с -Force
Remove-Item "$installerDir\CarRent-$version.exe" -Force -ErrorAction SilentlyContinue
& $jpackage @common --type exe --dest $installerDir --win-menu --win-menu-group CarRent --win-shortcut
if ($LASTEXITCODE) { throw "jpackage (exe) failed" }

if ($Portable) {
    if (Test-Path "$root\dist\app-image") { Remove-Item "$root\dist\app-image" -Recurse -Force }
    & $jpackage @common --type app-image --dest "$root\dist\app-image"
    if ($LASTEXITCODE) { throw "jpackage (app-image) failed" }
}

Remove-Item $inputDir -Recurse -Force
Write-Host "Installer: $installerDir\CarRent-$version.exe"
if ($Portable) { Write-Host "Portable:  $root\dist\app-image\CarRent\CarRent.exe" }
