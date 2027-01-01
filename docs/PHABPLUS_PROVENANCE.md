# Origin of the idea / Pochodzenie koncepcji

The original Lenovo PHAB Plus PB1-770M maintenance project (community LineageOS 19.1,
Android 12.1) addressed deep sleep and camera issues on top of Ricky Cheung's valuable
work. The owner additionally wanted a visible date as a built-in camera feature,
instead of having to install another camera application.

The device-specific TEST12 Camera DATE variant was physically exercised on the
PHAB Plus. The owner confirmed the final appearance after adjusting the date to
DD-MM-YYYY, yellow, bold, compact, bottom-right and approximately 1.5 times the
earlier experimental size. That camera used a targeted APK modification and a
repurposed HDR control in its particular build. It was not a portable source library.

The toolkit here is deliberately independent: new Java formatting, layout and Canvas
source; a dedicated opt-in setting; no targeted binary modifications and no dependency
on the Lenovo ROM. Its visual defaults are an approximation of the successful design.
The old hardware test is evidence for the desirability of the feature, not validation of
this implementation or proof of cross-device compatibility.

PL: Projekt stanowi przeniesienie **pomysłu**, nie binariów. Podziękowania dla autora
bazowego ROM-u i społeczności LineageOS. Testy wykonane na Lenovo dotyczyły
konkretnej aplikacji TEST12, a nie tego nowego renderera.
