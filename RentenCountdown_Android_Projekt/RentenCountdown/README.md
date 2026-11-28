# Renten-Countdown (Android)

Android-Studio-Projekt für einen Arbeitstage-Countdown bis zum Rentenbeginn am 01.08.2028.

## Funktionen
- Montag bis Freitag als reguläre Arbeitstage
- Deutsche gesetzliche Feiertage sowie bayerische Feiertage
- Schalter für Mariä Himmelfahrt (15. August), da dieser Feiertag in Bayern nur in Gemeinden mit überwiegend katholischer Bevölkerung gilt
- Eingabefeld für den noch verfügbaren Resturlaub; dieser wird als Gesamtzahl einmalig abgezogen und lokal auf dem Gerät gespeichert
- Automatische Neuberechnung beim Öffnen der App

## APK bauen
1. Android Studio installieren und dieses Projekt öffnen.
2. Gradle-Synchronisierung abwarten.
3. Menü **Build > Build Bundle(s) / APK(s) > Build APK(s)** wählen.
4. Die APK liegt anschließend normalerweise unter `app/build/outputs/apk/debug/app-debug.apk`.

## Hinweise zur Berechnung
Gezählt werden Werktage ab dem aktuellen lokalen Datum (heute einschließlich, sofern heute ein Werktag ist) bis einschließlich 31.07.2028. Der 01.08.2028 ist der erste Rententag und wird nicht mitgezählt.
Der Urlaubswert ist der vom Nutzer eingegebene noch offene Gesamturlaub, kein jährlicher Automatismus. Feiertage, die auf ein Wochenende fallen, werden nicht zusätzlich abgezogen.
Die App benötigt keine Internetverbindung und sendet keine Daten.
