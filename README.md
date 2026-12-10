# Turniej Mobilny

Natywna aplikacja mobilna na system Android napisana w języku **Kotlin**, przeznaczona do kompleksowej organizacji i obsługi lokalnych rozgrywek turniejowych. Umożliwia zarządzanie turniejami i drużynami, planowanie terminarza z wykrywaniem konfliktów boiskowych, wprowadzanie wyników oraz automatyczne wyliczanie tabeli rozgrywek z deterministycznym rozstrzyganiem remisów.

## Gałęzie repozytorium

* **`main`** — główna wersja aplikacji uruchamiana z czystą bazą danych SQLite (bez danych startowych).

* **`wersja-demo`** — wersja rozszerzona o klasę `DatabaseSeeder` oraz przycisk **„Dane demonstracyjne”** na ekranie startowym (`StartActivity`). Jednym kliknięciem czyści bazę w transakcji i ładuje gotowy zestaw testowy: 2 turnieje, 4 drużyny oraz 6 meczów (5 rozegranych z remisem punktowym do weryfikacji tabeli + 1 zaplanowany do testu wpisywania wyniku na żywo).

Przełączenie na gałąź demonstracyjną:

```bash
git checkout wersja-demo
```

## Funkcjonalności

### 1. Ekran startowy i nawigacja

* Ekran powitalny (`StartActivity`) z dedykowaną ikoną sportową i przejściem do głównego widoku aplikacji (`MainActivity`).

* Dolna nawigacja (`BottomNavigationView`) zapewniająca szybkie przełączanie między modułami: **Turnieje**, **Drużyny**, **Mecze**, **Tabela**, **Ustawienia**.

### 2. Zarządzanie turniejami

* Pełny CRUD turniejów (tworzenie, edycja, usuwanie) z wyborem daty wydarzenia.

* Walidacja wymaganych pól formularza.

* Kaskadowe usuwanie w bazie SQLite (`ON DELETE CASCADE`) — usunięcie turnieju automatycznie usuwa powiązane z nim drużyny i mecze.

### 3. Zarządzanie drużynami

* Dodawanie, edycja i usuwanie drużyn w obrębie wybranego turnieju.

* Walidacja pustych nazw oraz blokada duplikatów drużyn w ramach tego samego turnieju (bez rozróżniania wielkości liter).

### 4. Terminarz i mecze

* Chronologiczna lista meczów wybranego turnieju (`RRRR-MM-DD GG:MM`).

* Filtrowanie terminarza według wybranej drużyny.

* Formularz dodawania meczu z wyborem daty (`DatePickerDialog`) oraz godziny (`TimePickerDialog`).

* Blokada utworzenia meczu tej samej drużyny ze sobą.

* Wykrywanie i blokowanie konfliktów terminów na tym samym boisku w obrębie turnieju.

### 5. Szczegóły meczu i wyniki

* Dedykowana aktywność (`MatchDetailsActivity`) otwierana przez `Intent` z identyfikatorem meczu (`EXTRA_MATCH_ID`).

* Przełącznik statusu meczu (**Zaplanowany** / **Rozegrany**).

* Wpisywanie i edycja wyniku z walidacją liczb całkowitych oraz blokadą wartości ujemnych.

* Automatyczne odświeżanie terminarza i tabeli po powrocie z ekranu szczegółów.

### 6. Tabela rozgrywek

* Automatyczne przeliczanie klasyfikacji na podstawie meczów ze statusem `PLAYED` i nieujemnym wynikiem.

* **Punktacja:** wygrana = `3 pkt`, remis = `1 pkt`, porażka = `0 pkt`.

* **Deterministyczna kolejność rozstrzygania remisów:**

  1. Liczba punktów (`Pkt`) — malejąco

  2. Różnica bramek (`RB`) — malejąco

  3. Bramki zdobyte (`BZ`) — malejąco

  4. Liczba zwycięstw (`W`) — malejąco

  5. Nazwa drużyny — alfabetycznie (A–Z)

  6. Identyfikator drużyny (`id`) — rosnąco

### 7. Stabilność stanu i ustawienia

* Obsługa zmiany orientacji ekranu (`onSaveInstanceState`) we fragmentach (`TeamsFragment`, `MatchesFragment`, `StandingsFragment`) oraz w `MatchDetailsActivity` — zachowanie wybranego turnieju, filtra drużyny i niezapisanych wyników po obrocie urządzenia.

* Moduł ustawień aplikacji oparty na `SettingsManager`.

## Architektura i struktura projektu

Aplikacja rozdziela warstwę danych (SQLite + wzorzec Repository), czystą logikę domenową (niezależną od Android SDK) oraz warstwę interfejsu użytkownika (ViewBinding + Material 3).

```text
com.example.turniejmobilny
├── data
│   └── model
│       ├── Match.kt
│       ├── Team.kt
│       ├── Tournament.kt
│       ├── db
│       │   ├── DatabaseContract.kt
│       │   ├── TournamentDbHelper.kt
│       │   └── DatabaseSeeder.kt          # gałąź wersja-demo
│       ├── preferences
│       │   └── SettingsManager.kt
│       └── repository
│           ├── MatchRepository.kt
│           ├── TeamRepository.kt
│           └── TournamentRepository.kt
├── domain
│   ├── StandingsCalculator.kt             # algorytm tabeli (bez zależności Androida)
│   └── StandingsRow.kt
├── ui
│   ├── matches
│   │   ├── MatchAdapter.kt
│   │   ├── MatchDetailsActivity.kt
│   │   └── MatchesFragment.kt
│   ├── settings
│   │   └── SettingsFragment.kt
│   ├── standings
│   │   ├── StandingsAdapter.kt
│   │   └── StandingsFragment.kt
│   ├── teams
│   │   ├── TeamAdapter.kt
│   │   └── TeamsFragment.kt
│   └── tournaments
│       ├── TournamentAdapter.kt
│       └── TournamentsFragment.kt
├── MainActivity.kt
└── StartActivity.kt
```

## Schemat bazy danych SQLite

Baza danych: `turniej_mobilny.db` (zarządzana przez `TournamentDbHelper`). Obsługa kluczy obcych jest włączona w `onConfigure()` poprzez `db.setForeignKeyConstraintsEnabled(true)`.

| Tabela | Kolumny | Klucze obce / Relacje |
| ----- | ----- | ----- |
| `tournaments` | `_id`, `name`, `sport_type`, `event_date`, `created_at`, `status` | Tabela nadrzędna |
| `teams` | `_id`, `tournament_id`, `name` | `tournament_id` → `tournaments(_id)` (`ON DELETE CASCADE`) |
| `matches` | `_id`, `tournament_id`, `home_team_id`, `away_team_id`, `match_date_time`, `pitch`, `status`, `home_score`, `away_score` | `tournament_id` → `tournaments(_id)`, `home_team_id` / `away_team_id` → `teams(_id)` (`ON DELETE CASCADE`) |

## Technologie

* **Język:** Kotlin

* **UI:** Material Design 3, ViewBinding, `ConstraintLayout`, `RecyclerView`, `BottomNavigationView`

* **Baza danych:** SQLite (`SQLiteOpenHelper`)

* **Testy:** JUnit 4

## Testy jednostkowe

Logika wyliczania tabeli (`StandingsCalculator`) jest pokryta testami jednostkowymi JUnit w pliku:
`app/src/test/java/com/example/turniejmobilny/domain/StandingsCalculatorTest.kt`

Zakres testów:

* poprawne naliczanie punktów, bilansu bramek i pozycji w tabeli,

* ignorowanie meczów zaplanowanych (`SCHEDULED`), z brakiem wyniku (`null`), z ujemnym wynikiem oraz meczów tej samej drużyny ze sobą,

* rozstrzyganie remisów punktowych przez różnicę bramek (`RB`),

* rozstrzyganie remisów punktowych i bilansu przez bramki zdobyte (`BZ`),

* rozstrzyganie pełnego remisu statystyk alfabetycznie po nazwie drużyny.

Uruchomienie testów z terminala:

```bash
# Windows
gradlew.bat test

# Linux / macOS
./gradlew test
```

## Uruchomienie i budowanie

1. Sklonuj repozytorium i otwórz projekt w **Android Studio**.

2. Zsynchronizuj projekt z Gradle (**Sync Project with Gradle Files**).

3. Wybierz fizyczne urządzenie z Androidem lub emulator i uruchom aplikację (**Run 'app'**).

4. Aby samodzielnie zbudować paczkę instalacyjną: **Build → Build Bundle(s) / APK(s) → Build APK(s)** (wynikowy plik: `app/build/outputs/apk/debug/app-debug.apk`).

## Dystrybucja (plik APK)

Dla projektu zostanie wygenerowany gotowy plik instalacyjny **APK**, który będzie udostępniony do bezpośredniego pobrania i zainstalowania na urządzeniach z systemem Android (bez konieczności samodzielnego budowania projektu w Android Studio).