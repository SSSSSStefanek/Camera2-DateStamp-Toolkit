# Budowanie i testy na Windows, krok po kroku

## A. Rdzeń datownika
1. Zainstaluj Python 3.8+ i pełny JDK 17 (np. Temurin); dodaj do PATH.
2. Uruchom CMD.
~~~bat
cd /d C:\CAMERA_DATE_STAMP\REPO
java -version
python --version
python tools\run_host_tests.py
~~~
Testy nie potrzebują urządzenia ani Android SDK. Wynik PASS oznacza jedynie poprawność
sprawdzonych operacji rdzenia, nie potwierdzenie działania na Androidzie.

## B. Budowanie Androida lokalnie (opcjonalne)
1. Zainstaluj Android Studio lub Android SDK Command-line Tools.
2. Dodaj Android SDK Platform 35 i Build Tools 34.0.0, ustaw ANDROID_HOME
   lub lokalne local.properties. Nie publikuj pliku local.properties.
3. Pobierz Gradle 8.9 z https://gradle.org/releases/ i dodaj bin do PATH.
   AGP 8.7.3 i JDK 17: https://developer.android.com/build/releases/agp-8-7-0-release-notes
4. W CMD:
~~~bat
cd /d C:\CAMERA_DATE_STAMP\REPO
gradle --version
gradle :core:hostTest :datestamp-android:assembleDebug :sample:assembleDebug :datestamp-android:assembleDebugAndroidTest
~~~
Opcjonalnie utwórz wrapper: gradle wrapper --gradle-version 8.9.
Paczka nie zawiera Gradle/SDK ani binarnego wrappera. Przewidywany wynik to demo
sample\build\outputs\apk\debug\sample-debug.apk oraz AAR biblioteki.

### B2. Alternatywa: kompilacja w GitHub Actions
Sprawdzono pomyślnie na GitHubie (1 min 35 s). Nie trzeba instalować SDK na PC.
1. Otwórz repozytorium i zakładkę Actions.
2. Wybierz Build Android demo APK → Run workflow → main.
3. Po sukcesie otwórz przebieg, przewiń do Artifacts i pobierz Camera2-DateStamp-Demo.
4. Rozpakuj ZIP, sprawdź SHA-256 APK komendą:
~~~bat
certutil -hashfile Camera2-DateStamp-Demo-debug.apk SHA256
~~~
Porównaj z SHA256SUMS.txt. Do instalacji poniżej podaj ścieżkę do pobranego APK.
Workflow kompiluje testy instrumentacyjne, ale ich nie uruchamia.

## C. Podgląd na telefonie
Podłącz tylko jedno urządzenie autoryzowane do ADB. Użyj wiersza poleceń, nie TWRP.
ADB ma być w PATH; jeśli używasz narzędzi poprzedniego projektu:
~~~bat
set "PATH=C:\LENOVO_PB1-770M\ADB_TOOLS;%PATH%"
cd /d C:\CAMERA_DATE_STAMP\REPO
adb devices -l
adb install -r sample\build\outputs\apk\debug\sample-debug.apk
adb shell am start -n org.phabplus.datestamp.sample/.PreviewActivity
~~~
Demo ma własny pakiet i wyświetla przygotowane syntetyczne zdjęcie. Włącz datownik,
przełącz godzinę i położenie, wielkość, kolor. Nie wymienia aparatu i nie ma uprawnień
do kamery, plików ani internetu. Nie wykonuje zdjęć.
~~~bat
gradle :datestamp-android:connectedDebugAndroidTest
~~~
Wyniki znajdziesz w datestamp-android\build\reports\androidTests. Jeśli chcesz usunąć
wyłącznie testowe demo:
~~~bat
adb uninstall org.phabplus.datestamp.sample
~~~

## D. Testy po integracji z konkretnym aparatem
| Próba | Oczekiwany efekt |
|---|---|
| Datownik WYŁ | Bez nadruku, dotychczasowy zapis bez dodatkowej kompresji |
| Datownik WŁ, przód/tył | Żółta pogrubiona, poprawna data |
| Pion/poziom, odbicie przodu | Czytelny tekst w wybranym rogu, bez podwójnego obrotu |
| Tuż przed/po północy | Data wykonania, nie zapisu |
| Data z godziną | Brak obciętych cyfr |
| Różne rozdzielczości | Proporcjonalna wielkość i małe zużycie pamięci |
| Tło jasne/ciemne | Czytelny kontur |
| Seria zdjęć | Brak awarii, właściwy czas na każdym zdjęciu |
| Flesz, latarka, HDR, film | Bez zmian dotychczasowych funkcji |
| RAW/HDR/mało pamięci | Zachowany oryginał, komunikat o pominięciu |
| Galeria, udostępnianie | Prawidłowa orientacja, metadane, miniatura |
| Restart | Zapamiętane ustawienia |
| Czas zapisu | Porównanie ON/OFF, kilka prób |

Zapisz wersję aplikacji, model i wersję systemu. Testy wykonuj na aparacie, do którego
masz prawa. Nie publikuj niesprawdzonych APK jako uniwersalnych. Pliki z wynikami
nie powinny zawierać numerów seryjnych, współrzędnych ani prywatnych fotografii.
