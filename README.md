# KAMPUS

**KAMPUS** (Kompletny Akademicki Moduł Planowania i Usług Studenckich): backend zapisów na zajęcia, który nie przepełnia grup, gdy 2000 studentów klika o północy.

> Projekt w trakcie budowy. Gotowe są szkielet aplikacji, środowisko uruchomieniowe i schemat bazy. Postęp: sekcja [Status](#status).

## Problem

Zapisy na zajęcia na uczelni wyglądają zwykle tak samo:

- tura rusza o konkretnej godzinie, np. o 00:00;
- tysiące studentów klikają w tej samej sekundzie;
- w popularnych grupach jest kilkanaście miejsc;
- system zwalnia, zwraca błędy, a czasem zapisuje do grupy więcej osób, niż jest miejsc.

KAMPUS skupia się na tej jednej, najtrudniejszej sekundzie: jak przy tysiącach równoczesnych żądań nie przekroczyć limitu miejsc, nie zapisać nikogo podwójnie i pozostać szybkim. Domena jest celowo mała. To nie jest klon systemu dziekanatowego: bez ocen, rozliczeń i logowania przez uczelnię.

## Reguły biznesowe

| Reguła | Opis |
|---|---|
| R1 | Liczba zapisów do grupy nie przekracza jej limitu miejsc. |
| R2 | Student ma najwyżej jedną grupę z danego przedmiotu. |
| R3 | Grupy studenta nie nakładają się w czasie. |
| R4 | Zapis i wypis są możliwe tylko w trakcie aktywnej tury zapisów. |

## Stack

Java 25, Spring Boot 4.2, Maven, PostgreSQL 18 (Docker Compose), Flyway, Testcontainers.

## Uruchomienie

Wymagania: JDK 25 i działający Docker.

```bash
docker compose up -d
./mvnw test
./mvnw spring-boot:run
```

Na Windowsie zamiast `./mvnw` użyj `mvnw.cmd`.

Sprawdzenie, czy aplikacja działa i łączy się z bazą:

```bash
curl http://localhost:8080/actuator/health
```

Oczekiwana odpowiedź: `{"status":"UP"}`.

## Status

- [x] Setup: Spring Boot, PostgreSQL w Dockerze, Flyway, Testcontainers
- [x] Schemat bazy w migracjach Flyway
- [ ] CRUD: studenci, przedmioty, grupy, tury zapisów
- [ ] Dane testowe i CI
- [ ] Zapisy z regułami R1–R4
- [ ] Test współbieżności i strategie blokowania
- [ ] Idempotencja i testy obciążeniowe (k6)
- [ ] Dokumentacja API
