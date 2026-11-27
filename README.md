# Turniel mobilny

Natywna aplikajca do zarządzania amatorskimi turniejami sportowymi

## 1. Środowisko i technologia

* **IDE:** Android Studio
* **Język:** Kotlin
* **Warstwa widoków** Android Views (XML) + ViewBinding
* **Architektura:** Single-Activity (`MainActivity`) + Fragmenty (`TournamentListFragment`, `TournamentDetailFragment`, `MatchDetailFragment`) + `ViewModel` (`LiveData`)
* **System budowania:** Gradle (Kotlin DSL – `build.gradle.kts`)
* **Minimalne SDK:** API 26 (Android 8.0)
* **Testy:** JUnit 4 (testy jednostkowe logiki obliczania tabeli i walidacji wyników)

## 2. Instrukcja uruchomienia

1. Sklonuj repozytorium:
   ```bash
   git clone [https://github.com/M4niek23/Turniej-Mobilny.git](https://github.com/M4niek23/Turniej-Mobilny.git)