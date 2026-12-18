# OpenVision TV 0.1
 
[Pobierz OpenVision-TV-0.1.apk](https://github.com/Baniak88/OpenVision/raw/refs/heads/main/downloads/OpenVision-TV-0.1.apk) · [SHA-256](SHA256SUMS)

Plik w downloads zachowuje oryginalny podpis testowy 0.1. Automatyczne kompilacje z Actions mają osobne podpisy.
Wersja testowa na Androida 8+ w poziomie. Obsługuje Android TV i urządzenia Fire OS z API 26 lub nowszym. Vega OS nie instaluje APK.

## Pierwsze uruchomienie
Otwórz APK na Androidzie lub z Chromebooka połączonego z telewizorem przez ADB wykonaj `adb install OpenVision-TV-0.1.apk`. Aplikacja ma własny identyfikator pl.openvision.live. Nie zastępuje OKTV. Klucz jest testowy. Instalacja kompilacji z innym podpisem wymaga usunięcia poprzedniej wersji i kasuje ulubione.

Strzałkami wybierz kategorię i zatwierdź OK. Wybierz kanał. Podczas oglądania góra i dół zmieniają kanał. OK, dotknięcie obrazu lub Wstecz wraca do listy. Gwiazdka zapisuje ulubione. TVP VOD i Serwisy otwierają zewnętrzny odtwarzacz lub przeglądarkę. Logowanie, dostęp regionalny i warunki nadawców obowiązują również w tej aplikacji. W UK do telewizji na żywo potrzebna jest TV Licence. tuTV jest odnośnikiem do serwisu dla zaproszonych użytkowników w UE.

## Źródła i ograniczenia
15 wpisów w assets/list.m3u pochodzi z wybranych pozycji https://github.com/Free-TV/IPTV i https://github.com/iptv-org/iptv. Adresy w tej wersji są stałe. BBC One to Yorkshire. Fragmenty HLS sprawdzono poza urządzeniem przez ffprobe, bez weryfikacji treści obrazu ani ciągłości emisji. Przed publiczną dystrybucją sprawdź prawa do transmisji. Aplikacja używa systemowego VideoView. Brak EPG, DRM i obsługi zewnętrznych skryptów.
Katalog TVP odświeża się przy otwarciu oraz ręcznie. Kopia listy, ulubione i potwierdzenie BBC są lokalne. Serwery nadawców otrzymują adres IP podczas połączenia.
Parser zaadaptowano do Javy z M3uParser.kt z https://github.com/SERFF/iptv-app (Apache 2.0). Zapytanie do TVP oparto na main.py z https://github.com/kpl-addons/plugin.video.kpl.tvp (MIT). Licencje w licenses/.

## Budowanie
JDK 17, Android SDK Platform 35 i Build Tools 35.0.0, zip, ANDROID_HOME ustawiony na SDK. Uruchom bash build.sh. Wynik w out/. Workflow GitHub Actions tworzy nowy klucz testowy na czystym runnerze. Nie używaj go do publikacji. Testy listy opisuje workflow. Test sieciowy wymaga Python 3, curl i ffprobe i działa z katalogu projektu przez python3 tests/probe.py.
