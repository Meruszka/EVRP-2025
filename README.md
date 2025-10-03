# EVRP-2025

Projekt EVRP-2025 to implementacja algorytmów ewolucyjnych do rozwiązywania problemu trasowania pojazdów elektrycznych (Electric Vehicle Routing Problem, EVRP). Celem projektu jest znalezienie optymalnych tras dla floty pojazdów elektrycznych, uwzględniając ograniczenia takie jak zasięg baterii, punkty ładowania oraz rozmieszczenie klientów. <br>
Projekt został stworzony w ramach pracy magisterskiej na Uniwersytecie Gdańskim.

## Struktura projektu

- `EVRP/`
	- `pom.xml` – konfiguracja projektu Maven.
	- `data/` – przykładowe instancje problemu EVRP w formacie `.evrp`.
	- `src/`
		- `main/java/org/smerski/` – kod źródłowy:
			- `EvolutionEngine.java` – główny silnik ewolucyjny.
			- `Main.java` – punkt wejścia programu.
			- `crossover/`, `mutation/`, `selection/`, `fitness/`, `population/`, `domain/` – moduły algorytmów genetycznych.
            - `helper/`  – klasy pomocnicze.

## Wymagania

- Java 21
- Maven

## Instalacja i uruchomienie

1. **Budowa projektu**:
	 W katalogu głównym uruchom:
	 ```shell
	 mvn clean install
	 ```

2. **Uruchomienie programu**:
	 ```shell
	 mvn exec:java -Dexec.mainClass="org.smerski.Main" -Dexec.args="ścieżka/do/pliku.evrp"
	 ```
	`ścieżka/do/pliku.evrp` – ścieżka do pliku z instancją problemu (np. `EVRP/data/E-n29-k4-s7.evrp`).

## Instrukcja obsługi

Po zbudowaniu projektu możesz uruchomić algorytm na wybranej instancji problemu. Przykład:

```shell
mvn exec:java -Dexec.mainClass="org.smerski.Main" -Dexec.args="EVRP/data/E-n29-k4-s7.evrp"
```

### Format plików wejściowych

Pliki `.evrp` zawierają opis instancji problemu trasowania pojazdów elektrycznych. Szczegóły formatu znajdują się w `EVRP/data/README.txt`.

### Wyniki

Po zakończeniu działania algorytmu wyniki (najlepsza trasa, koszt, czas obliczeń) są wyświetlane w konsoli z podziałem na generacje. Wyniki zostają zapisane również do pliku `results.csv` w katalogu głównym projektu.

## Rozszerzanie projektu

Kod źródłowy jest modularny – możesz dodawać własne operatory krzyżowania, mutacji, selekcji, modyfikować funkcję oceny (`fitness`) lub generowanie populacji. Każdy moduł znajduje się w osobnym pakiecie i zawiera klasę abstrakcyjną lub interfejs, który należy zaimplementować.

## Autor

Projekt stworzony przez Szymon Merski.
