# Camera2-DateStamp-Toolkit — datownik dla aplikacji aparatu

[English](README.md) · [Integracja](docs/pl/INTEGRACJA.md) · [Budowanie i testy](docs/pl/BUDOWANIE_TESTY.md)

**Datownik jako opcja w aparacie, z którego użytkownik już korzysta.**

Brak możliwości trwałego naniesienia daty wykonania zdjęcia jest dla wielu osób,
w tym autora projektu Lenovo PHAB Plus, powodem instalowania alternatywnej aplikacji.
Tymczasem wystarczy użyteczna funkcja w dotychczasowym aparacie: niezależny przełącznik
datownika WŁ/WYŁ. Zachęcamy twórców aparatów i ROM-ów do samodzielnej adaptacji kodu.

Po włączeniu ustawienie domyślne daje napis **01-01-2027**: żółty, pogrubiony,
zwarty, w prawym dolnym rogu, z delikatnym ciemnym obrysem. Datownik jest domyślnie
WYŁĄCZONY; zdjęcia zrobione wcześniej nie są modyfikowane. Można zmienić format,
godzinę, pozycję, rozmiar i kolor.

## Zawartość
- core — format daty, utrwalenie chwili zdjęcia i ustawień, obliczanie położenia;
- datestamp-android — rysowanie na kopii gotowego obrazu SDR;
- sample — podgląd na syntetycznej ilustracji, przełączniki i regulacja;
- examples — przykład integracji z istniejącą aplikacją;
- dokumentacja PL/EN i testy.

## Uruchomienie testów rdzenia
W wierszu polecenia, w katalogu repozytorium (Python 3 i JDK 17+):
~~~bat
python tools\run_host_tests.py
~~~

Podgląd Androida buduje się osobno. Szczegóły w [instrukcji budowania](docs/pl/BUDOWANIE_TESTY.md).
Kod nie ingeruje w HAL, jądro, wideo, latarkę, flesz ani HDR.

## Status
Wersja źródłowa **v0.1.0-alpha.1**. W projekcie PHAB Plus datownik o takim wyglądzie
działał fizycznie w aparacie LineageOS 19.1, ale tamta implementacja była inna,
dostosowana do konkretnego APK. Nowy niezależny kod przeszedł 3090 asercji na Windows,
prawidłowo skompilował się w GitHub Actions, a demonstracyjny APK uruchomił się na
Lenovo PHAB Plus PB1-770M (Android 12.1 / LineageOS 19.1). Zaobserwowano żółty
datownik na syntetycznej ilustracji i działający interaktywny interfejs. Napis
14-07-2023 odpowiadał zegarowi telefonu. Testy instrumentacyjne skompilowano,
ale nie uruchomiono; integracja z zapisem prawdziwych zdjęć wymaga osobnych testów.
Nie jest to uniwersalny ZIP TWRP ani gotowa łata na każdy aparat.

### Działające demo na telefonie

<img src="docs/DEMO_SCREENSHOT.png" alt="Datownik na Lenovo PHAB Plus, wybrany lewy dolny róg" width="380">

*Rzeczywisty zrzut demonstracyjnej aplikacji; nie jest to fotografia wykonana aparatem.
Domyślny prawy dolny róg zmieniono na lewy dolny.* [Wyniki testów](docs/TEST_RESULTS.md).
Debugowy APK można zbudować przez [GitHub Actions](.github/workflows/build-android-demo.yml),
bez instalowania Android SDK lokalnie.
Projekt nie zawiera APK z ROM-u ani jego binariów. [Pochodzenie](docs/PHABPLUS_PROVENANCE.md)
i [licencjonowanie](ATTRIBUTION_AND_LICENSING.md).
