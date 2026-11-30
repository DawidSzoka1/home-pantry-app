# Home Pantry App: domowa spiżarnia na Androidzie

Aplikacja mobilna do pilnowania tego, co jest w domu: lodówka, spiżarnia, zamrażarka, terminy ważności,
przepisy z tego, co zostało, i dzienne makro. Moja praca licencjacka (Informatyka, Uniwersytet w Białymstoku,
2026). Aplikacja na Androida rozmawia z własnym REST API w Django, a kontami zarządza Keycloak.

> **English summary:** an Android app (Kotlin, Jetpack Compose) for managing a home pantry, built as my
> bachelor's thesis. Barcode scanning with ML Kit and Open Food Facts, expiry tracking, recipes with
> nutrition and "can I cook this with what I have", recipe recommendations (content-based + collaborative
> filtering) and daily macro tracking. Backend: Django 5 + DRF, PostgreSQL, Keycloak (JWT). The app is in
> Polish and English, with light and dark themes.

| Start | Lodówka | Przepisy | Makro |
|---|---|---|---|
| ![Ekran startowy](docs/screenshots/home.webp) | ![Lodówka](docs/screenshots/lodowka.webp) | ![Przepisy](docs/screenshots/przepisy.webp) | ![Dzienne makro](docs/screenshots/makro.webp) |

## Co umie

- **Magazyny:** lodówka, spiżarnia, zamrażarka albo własne miejsca z ikoną. Każda pozycja ma ilość i termin
  ważności, a magazyn pokazuje statystyki (co się zaraz przeterminuje, wartości odżywcze, rozkład NutriScore)
  i historię zmian.
- **Skaner kodów kreskowych** (CameraX + ML Kit): produkt pobiera się z Open Food Facts razem z wartościami
  odżywczymi, NutriScore, grupą NOVA i alergenami. Produkt bez kodu można dodać ręcznie, ze zdjęciem.
- **Przepisy:** składniki z ilościami w różnych jednostkach (przeliczanie jednostek), wartości odżywcze liczone
  automatycznie i informacja, czy przepis da się zrobić z tego, co jest w domu. Po ugotowaniu składniki
  schodzą z magazynu, najpierw te z najkrótszym terminem.
- **Rekomendacje przepisów:** podobieństwo przepisów (składniki, kategoria, tagi) i filtrowanie kolaboratywne
  (co lubią podobni użytkownicy), z uwzględnieniem polubień, ugotowanych dań, diety i alergii.
- **Dzienne makro:** cele (kalorie, białko, tłuszcz, węglowodany), posiłki z produktów i przepisów, historia
  dni oraz średni NutriScore i grupa NOVA z dnia.
- **Powiadomienia:** produkt się kończy albo przeterminuje w ciągu 7 dni.
- **Konto:** rejestracja, logowanie, zmiana i reset hasła; aplikacja po polsku i angielsku, jasny i ciemny motyw.

## Jak to działa

```
 Aplikacja Android  ──REST (JSON)──►  Django + DRF  ──►  PostgreSQL
 (Kotlin, Compose,                        │
  Retrofit, ML Kit)                       ├──►  Keycloak (konta, tokeny JWT)
                                          └──►  Open Food Facts (dane produktów)
```

Aplikacja łączy się tylko z backendem. Backend loguje użytkownika w Keycloaku i oddaje aplikacji token, a przy
każdym żądaniu sprawdza jego podpis kluczami publicznymi Keycloaka (JWKS). Token idzie w nagłówku
`token: Bearer <access_token>`. Lista endpointów jest w [`backend/README.md`](backend/README.md).

## Technologie

- **Android:** Kotlin, Jetpack Compose, MVVM (ViewModel + StateFlow), Retrofit, CameraX, ML Kit Barcode Scanning
- **Backend:** Python, Django 5.2, Django REST Framework, django-filter, PostgreSQL 15, PyJWT, Pillow
- **Konta:** Keycloak 20
- **Narzędzia:** Docker Compose, pytest + factory_boy, ruff, mypy, pre-commit

## Uruchomienie lokalnie

Potrzebne: Docker z Docker Compose, Python 3.10+ i Android Studio (z emulatorem albo telefon z Androidem 7.0+).

### 1. Baza i Keycloak

```bash
docker compose --env-file dev-docker.env up -d
```

- PostgreSQL na porcie `55432`: bazy `keycloak` i `pantry-backend`, użytkownik aplikacji `myapp` (z `init-db.sql`).
- Keycloak na http://localhost:8090 (panel: `admin`, hasło z `dev-docker.env`). Realm `keycloak-pantry`
  z klientem `pantry-rest-api` importuje się sam z katalogu `keycloak/` przy pierwszym starcie (około minuty).

`dev-docker.env` zawiera wyłącznie wartości do lokalnego środowiska deweloperskiego.

### 2. Backend

```bash
cd backend
python3 -m venv .venv
source .venv/bin/activate
pip install -e ".[dev]"
python manage.py migrate
python manage.py seed                      # konto demo i przykładowe dane (niżej)
python manage.py runserver 0.0.0.0:8000
```

Ustawienia backend czyta z `dev-docker.env` w katalogu głównym repozytorium.

### 3. Aplikacja

Otwórz katalog `Frontend/` w Android Studio. W
[`RequestConstants.kt`](Frontend/app/src/main/java/com/dawid/frontend/global/apiTools/RequestConstants.kt)
ustaw adres backendu w `BASE_URL`:

- emulator: `http://10.0.2.2:8000/` (tak emulator widzi komputer),
- telefon w tej samej sieci Wi-Fi: `http://<IP komputera>:8000/`.

Potem **Run** w Android Studio albo z terminala: `cd Frontend && ./gradlew installDebug`.

## Dane testowe

```bash
python manage.py seed
```

Komenda tworzy konto **`demo123` / `Demo123!`** (w Keycloaku i w bazie) i wypełnia je danymi:

- 4 magazyny z około 25 produktami o różnych terminach ważności (kilka zaraz się przeterminuje),
- 15 przepisów ze składnikami i wartościami odżywczymi,
- profil diety, alergie, polubienia i ugotowane dania, na których opierają się rekomendacje,
- cele makro i historię jedzenia z ostatnich 30 dni,
- powiadomienia i pytanie w pomocy.

Produkty pobierają się z Open Food Facts (razem ze zdjęciami). Bez internetu albo przy limicie zapytań OFF
seed używa wbudowanej listy produktów; to samo wymusza `--skip-off`. Inne konto: `--username`, `--email`,
`--password`. Seed uruchomiony drugi raz dla tego samego konta dokłada dane, więc do czystego startu wyczyść
bazę (`docker compose --env-file dev-docker.env down -v`, potem kroki od początku).

## Testy i jakość kodu

```bash
cd backend
pytest              # testy (pytest-django, factory_boy); tworzą osobną bazę testową
ruff check .        # linter
mypy .              # typy
```

Na Linuksie te same polecenia (i uruchomienie wszystkiego naraz) są w `Makefile`: `make help`.

## Struktura

```
Frontend/                 aplikacja na Androida (Kotlin, Jetpack Compose)
  app/src/main/java/com/dawid/frontend/
    auth/ inventory/ inventoryItem/ recipe/ macro/ scanner/ notifications/ ...   ekrany (MVVM)
    global/               klient API, cache, wspólne komponenty
backend/                  REST API (Django + DRF)
  users/                  konta, logowanie przez Keycloak, weryfikacja tokenów
  inventory/              magazyny, pozycje, historia, statystyki
  products/               produkty, Open Food Facts, jednostki, alergeny, zdjęcia
  recipe/                 przepisy, składniki, wartości odżywcze, rekomendacje
  macros/                 cele i dzienny dziennik jedzenia
  notifications/          powiadomienia o terminach i brakach
  support/                pytania i odpowiedzi w pomocy
  utils/                  kompresja zdjęć, komenda seed
keycloak/                 realm Keycloaka importowany przy starcie
docker-compose.yml        PostgreSQL + Keycloak do pracy lokalnej
```

## Autor

Dawid Szoka, [GitHub](https://github.com/DawidSzoka1)
