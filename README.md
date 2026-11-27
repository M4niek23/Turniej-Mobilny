# Turniej Mobilny

Natywna aplikacja Android do zarządzania amatorskimi turniejami sportowymi (prototyp realizowany w ramach przedmiotu **Systemy urządzeń mobilnych**). Inspiracją funkcjonalną jest serwis Tournify — projekt jest samodzielną implementacją bez kopiowania kodu, interfejsu ani korzystania z zewnętrznego API.

---

## 1. Środowisko i technologie

* **IDE:** Android Studio (wersja stabilna)
* **Język:** Kotlin
* **Warstwa widoków:** Android Views (XML) + ViewBinding
* **Architektura:** Single-Activity (`MainActivity`) + Fragmenty (`TournamentListFragment`, `TournamentDetailFragment`, `MatchDetailFragment`) + `ViewModel` (`LiveData`)
* **System budowania:** Gradle (Kotlin DSL – `build.gradle.kts`)
* **Minimalne SDK:** API 26 (Android 8.0)
* **Testy:** JUnit 4 (testy jednostkowe logiki obliczania tabeli i walidacji wyników)

---

## 2. Instrukcja uruchomienia

1. Sklonuj repozytorium:
   ```bash
   git clone [https://github.com/M4niek23/Turniej-Mobilny.git](https://github.com/M4niek23/Turniej-Mobilny.git)
   ```
2. Otwórz sklonowany folder w **Android Studio** (*File → Open*) i poczekaj na zakończenie synchronizacji Gradle (**Gradle Sync**). Plik `local.properties` zostanie wygenerowany automatycznie.
3. Wybierz emulator w **Device Manager** (np. Pixel 8) lub podłącz fizyczny telefon z włączonym **Debugowaniem USB**.
4. Kliknij **Run** (`Shift + F10`), aby zbudować i uruchomić aplikację.
5. Aby uruchomić testy jednostkowe, kliknij prawym przyciskiem na `app/src/test/java/com/example/turniejmobilny/StandingsCalculatorTest.kt` i wybierz **Run 'StandingsCalculatorTest'**.

---

## 3. Przypadki użycia (Use Cases)

1. **Przeglądanie listy turniejów:** Użytkownik uruchamia aplikację i widzi listę dostępnych turniejów wraz z dyscypliną i datą (z obsługą pustej listy).
2. **Podgląd terminarza i tabeli:** Po wybraniu turnieju użytkownik widzi aktualną tabelę obliczaną automatycznie z rozegranych meczów oraz listę wszystkich spotkań z godziną, boiskiem i statusem.
3. **Wprowadzanie i edycja wyniku meczu:** Użytkownik wybiera mecz z terminarza, wpisuje wynik gospodarzy i gości, oznacza mecz jako zakończony i zapisuje zmiany. Tabela przelicza się automatycznie.
4. **Walidacja błędnych danych:** Próba zapisania ujemnego wyniku lub niepełnego wyniku dla meczu zakończonego zostaje odrzucona z czytelnym komunikatem błędu.
5. **Udostępnianie wyniku:** Z poziomu szczegółów meczu użytkownik może wysłać sformatowany wynik do innych aplikacji systemowych za pomocą systemowego `Intent` (`ACTION_SEND`).

### Przejścia między ekranami

```text
[TournamentListFragment] (Lista turniejów)
          │
          │ wybór turnieju (przekazanie tournamentId)
          ▼
[TournamentDetailFragment] (Tabela + Terminarz meczów)
          │
          │ wybór meczu (przekazanie matchId)
          ▼
[MatchDetailFragment] (Szczegóły i edycja wyniku)
          ├──► Zapisz wynik ──► powrót do TournamentDetailFragment (przeliczenie tabeli)
          └──► Udostępnij   ──► systemowe okno udostępniania (Intent.ACTION_SEND)
```

---

## 4. Zasady punktacji i obliczania tabeli

Tabela jest wyliczana dynamicznie wyłącznie na podstawie meczów o statusie `FINISHED` (`StandingsCalculator`):
* **Wygrana:** 3 pkt
* **Remis:** 1 pkt
* **Porażka:** 0 pkt

**Kolejność w tabeli przy remisie punktowym (tie-breaker):**
1. Większa liczba punktów (`points`).
2. Lepszy bilans bramek (`goalsFor - goalsAgainst`).
3. Większa liczba bramek zdobytych (`goalsFor`).
4. Kolejność alfabetyczna nazwy drużyny (`teamName`).

---

## 5. Architektura danych i praca offline

* **Obecny prototyp:** Lokalne utrwalanie danych w `SharedPreferences` (serializacja JSON) z oddzieloną warstwą `TournamentRepository`. Dane przetrwają obrót ekranu oraz całkowite zamknięcie i ponowne uruchomienie aplikacji.
* **Docelowe rozwiązanie (kolejny etap):** Lokalna baza danych **Room (SQLite)**.
* **Uzasadnienie:** Aplikacja turniejowa często działa na halach lub boiskach o słabym zasięgu sieci. Podejście *offline-first* oparte o lokalną bazę Room gwarantuje pełną funkcjonalność bez dostępu do Internetu, brak błędów sieciowych podczas wpisywania wyników na żywo oraz prostą możliwość późniejszego dołożenia synchronizacji z własnym REST API.

---

## 6. Dane testowe

Aplikacja zawiera wbudowany zestaw startowy:
* **Puchar WSB Merito 2026 (Futsal 5v5):** 4 drużyny (*FC Chorzów*, *KS Katowice*, *Gliwice United*, *Zabrze Stars*) oraz 6 meczów (system każdy z każdym), w tym mecze zakończone (również remis 2:2) oraz mecze nierozstrzygnięte (`SCHEDULED`).
* **Turniej Zimowy (Pusty):** turniej bez drużyn i meczów, służący do weryfikacji obsługi pustej listy.

---

## 7. Znane ograniczenia

* Brak formularza dodawania nowych turniejów i drużyn z poziomu interfejsu (zestaw startowy jest zdefiniowany w repozytorium).
* Dane zapisywane są lokalnie na jednym urządzeniu — brak synchronizacji w czasie rzeczywistym między wieloma użytkownikami.
* Brak panelu sędziów, rejestracji uczestników i automatycznego generatora drabinki pucharowej (zaplanowane jako ewentualne rozszerzenia).

---

## 8. Źródła

* Dokumentacja Android Developers (Activity lifecycle, Fragments, Intents, ViewBinding, Testing): https://developer.android.com/docs
* Dokumentacja języka Kotlin: https://kotlinlang.org/docs/home.html
* Inspiracja domenowa: https://www.tournifyapp.com/