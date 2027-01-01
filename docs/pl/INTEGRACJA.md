# Integracja krok po kroku

## 1. Znajdź miejsce w kodzie aparatu
Camera2 jest API; konkretne aparaty mają różne implementacje. W legalnie posiadanym
kodzie aplikacji znajdź obsługę migawki, ustawień i zapis pełnego zdjęcia. Nie dodawaj
daty na samym podglądzie ani na filmie. EXIF DateTimeOriginal zapisuje metadane, które
nie są nadrukiem.

## 2. Dodaj moduły
Do projektu Gradle dołącz core oraz datestamp-android; w module aplikacji dodaj
implementation project(':datestamp-android') po dostosowaniu wersji narzędzi.
W projekcie AOSP/Soong można zamiast tego dołączyć cztery pliki Java w odpowiednich
pakietach do własnej konfiguracji budowania. Biblioteka nie wymaga zewnętrznych
bibliotek runtime poza Androidem/Java. Minimalne API renderera to 21.

## 3. Osobny przełącznik
Dodaj pozycję „Datownik” WŁ/WYŁ w menu. Zapamiętuj stan w preferencjach, domyślnie
false. Przykład kodu przełącznika i adaptera zapisu:
[CameraSaveIntegration.java](../../examples/CameraSaveIntegration.java).
Nie przejmuj przełącznika HDR: w nowym aparacie jest to niezależna funkcja.

## 4. Chwila wykonania zdjęcia
W chwili wyzwolenia migawki zapamiętaj ustawienia i czas zegara, np.
System.currentTimeMillis(). Jeśli aplikacja ma dokładniejszy czas w epoce Unix, użyj go.
Nie podawaj bez konwersji monotonicznego SENSOR_TIMESTAMP. Dla serii zdjęć każde
powinno mieć własny StampRequest. Data nie jest liczona dopiero przy zapisie pliku.

~~~java
StampOptions options = StampOptions.builder()
        .enabled(preferences.getBoolean("datestamp_enabled", false))
        .build();
StampRequest request = new StampRequest(options, shutterWallClockMs);
~~~

## 5. Zapis
- WYŁ: pomiń dekodowanie i ponowną kompresję dla datownika. Zachowaj oryginalną ścieżkę.
- WŁ: przygotuj już poprawnie obrócony Bitmap SDR w docelowej orientacji zdjęcia,
  z zachowaniem normalnej polityki odbicia przedniej kamery.
- Wywołaj poniższy kod na wątku zapisu, nie w wątku interfejsu.

~~~java
BitmapDateStamp.Result r = BitmapDateStamp.renderCopy(uprightSdrBitmap, request);
if (r.hasStamp()) {
    // Zapisz r.bitmap jako JPEG używając dotychczasowych ustawień jakości.
    // Zachowaj potrzebne metadane, nie obracaj zdjęcia drugi raz przez EXIF.
    // Zwolnij kopię dopiero po zakończeniu zapisu i wszystkich operacji.
} else {
    // Zapisz oryginał. Zasygnalizuj błąd datownika, jeśli był włączony.
}
~~~

Nie usuwaj oryginalnych bajtów przed prawidłowym zakończeniem zapisu nowej wersji.
Render nie koduje JPEG, nie zapisuje plików i nie kopiuje EXIF. To zadanie aplikacji
hostującej. Upewnij się, że orientacja EXIF odpowiada zapisanym pikselom, przenieś
potrzebne metadane i popraw miniaturę. GPS tylko zgodnie z polityką prywatności
aplikacji. Dla RAW, szerokiego gamutu, Ultra HDR/gainmap i obrazów o większej głębi
kolorów pomiń datownik, chyba że opracowano i sprawdzono odrębną obsługę.

## 6. Parametry
| Parametr | Domyślnie | Znaczenie |
|---|---|---|
| enabled | false | Datownik WYŁ |
| pattern | dd-MM-yyyy | DD-MM-RRRR na zdjęciu; w Javie małe yyyy |
| locale | Locale.US | Cyfry łacińskie |
| timeZone | lokalna strefa przy konfiguracji | Można ustawić świadomie |
| corner | BOTTOM_RIGHT | Prawy dolny róg |
| textSizeFraction | 0.045 | Rozmiar fontu względem krótszego boku, nie wysokość widocznych cyfr |
| marginFraction | 0.008 | Margines względem krótszego boku |
| textScaleX | 0.88 | Zwarty napis |
| fillArgb | 0xFFFFFF00 | Żółty |
| outlineArgb | 0xFF191919 | Ciemny obrys |
| outlineFraction | 0.035 | Grubość obrysu względem rozmiaru fontu |
| fontFamily | sans-serif | Font systemowy |
| bold | true | Pogrubienie |

Przykład: opcjonalny czas przez .pattern(StampOptions.DATE_AND_TIME). Położenie można
zmienić na BOTTOM_LEFT, TOP_LEFT, TOP_RIGHT. Rozmiar dostosuj do aparatu i zdjęcia.
Kod Canvas odtwarza koncepcję, nie identyczne piksele datownika TEST12.

## 7. Błędy i ochrona zdjęć
STAMPED oznacza nowy obraz; pozostałe statusy (DISABLED, TOO_LARGE, TOO_SMALL,
UNSUPPORTED_BITMAP, RENDER_FAILED, OUT_OF_MEMORY) zwracają niezmieniony oryginał.
Nieprawidłowe wywołanie programistyczne (np. null, zwolniony bitmap) jest wyjątkiem.
Limit 16 mln pikseli dotyczy dodatkowej kopii (do ok. 64 MB ARGB_8888), nie całej
pamięci aparatu. W starszych telefonach zmniejsz limit i zmierz zużycie pamięci.
Nie utrudniaj użytkownikowi robienia zdjęć w razie błędu datownika — zachowaj zdjęcie,
wyświetl informację o pominięciu nadruku i zbierz diagnostykę bez prywatnych danych.
