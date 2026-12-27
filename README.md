# KAMPUS

[![CI](https://github.com/bl3jzi/kampus/actions/workflows/ci.yaml/badge.svg?branch=main)](https://github.com/bl3jzi/kampus/actions/workflows/ci.yaml)

**KAMPUS** (Kompletny Akademicki Moduł Planowania i Usług Studenckich): backend zapisów na zajęcia, który nie przepełnia grup, gdy 2000 studentów klika o północy.

> Projekt w trakcie budowy. Działa zarządzanie studentami, przedmiotami, grupami i turami. Same zapisy na zajęcia to następny etap. Postęp: sekcja [Status](#status).

## Problem

Zapisy na zajęcia na uczelni wyglądają zwykle tak samo:

- tura rusza o konkretnej godzinie, np. o 00:00;
- tysiące studentów klikają w tej samej sekundzie;
- w popularnych grupach jest kilkanaście miejsc;
- system zwalnia, zwraca błędy, a czasem zapisuje do grupy więcej osób, niż jest miejsc.

KAMPUS skupia się na tej jednej, najtrudniejszej sekundzie: jak przy tysiącach równoczesnych żądań nie przekroczyć limitu miejsc, nie zapisać nikogo podwójnie i pozostać szybkim. Domena jest celowo mała. To nie jest klon systemu dziekanatowego: bez ocen, rozliczeń i logowania przez uczelnię.

## Reguły biznesowe

| Reguła | Opis | Stan |
|---|---|---|
| R1 | Liczba zapisów do grupy nie przekracza jej limitu miejsc. | baza pilnuje licznika `taken`, logika zapisu w budowie |
| R2 | Student ma najwyżej jedną grupę z danego przedmiotu. | pilnuje baza, logika zapisu w budowie |
| R3 | Grupy studenta nie nakładają się w czasie. | w budowie |
| R4 | Zapis i wypis są możliwe tylko w trakcie aktywnej tury zapisów. | w budowie |

## Stack

Java 25, Spring Boot 4.2, Maven, PostgreSQL 18 (Docker Compose), Flyway, JUnit, Mockito, Testcontainers, GitHub Actions.

## Schemat bazy

```mermaid
erDiagram
    courses ||--o{ class_groups : "ma grupy"
    class_groups ||--o{ enrollments : "ma zapisy"
    students ||--o{ enrollments : "zapisuje się"

    students {
        int id PK
        varchar index_number UK
        varchar first_name
        varchar last_name
        varchar email UK
    }
    courses {
        int id PK
        varchar name UK
        int ects
    }
    class_groups {
        int id PK
        int course_id FK
        varchar lecturer
        int day_of_week
        time start_time
        time end_time
        varchar room
        int capacity
        int taken
        int version
    }
    enrollments {
        int id PK
        int student_id FK
        int group_id FK
        int course_id FK
        timestamptz created_at
    }
    enrollment_rounds {
        int id PK
        varchar name
        timestamptz starts_at
        timestamptz ends_at
    }
```

`PK` to klucz główny, `FK` klucz obcy, a `UK` wartość unikalna.

- `students.index_number`: 6 cyfr, nadaje go baza.
- `class_groups.day_of_week`: liczba 1–7, gdzie 1 to poniedziałek.
- `class_groups.capacity` to limit miejsc, a `taken` liczba zajętych.
- `class_groups.version`: przygotowana pod blokadę optymistyczną, jeszcze nieużywana.
- `enrollment_rounds` nie ma relacji z innymi tabelami, bo tura dotyczy wszystkich zapisów naraz.

Najważniejsze ograniczenia w bazie:

| Ograniczenie | Co gwarantuje |
|---|---|
| `CHECK (taken BETWEEN 0 AND capacity)` | licznik zajętych miejsc nie przekroczy limitu |
| `UNIQUE (student_id, course_id)` w `enrollments` | jedna grupa z przedmiotu na studenta (R2) |
| klucz obcy `(group_id, course_id)` w `enrollments` | przedmiot w zapisie zgadza się z przedmiotem grupy |
| indeks unikalny na `lower(email)` | `Jan@...` i `jan@...` to ten sam adres |
| `ON DELETE RESTRICT` w `enrollments` | nie da się usunąć studenta ani grupy, które mają zapisy |

Schemat tworzą migracje Flyway z katalogu [`src/main/resources/db/migration`](src/main/resources/db/migration).

## API

Każdy z zasobów dziekanatu ma pełny CRUD:

| Zasób | Ścieżka |
|---|---|
| Studenci | `/api/admin/students` |
| Przedmioty | `/api/admin/courses` |
| Grupy | `/api/admin/groups` |
| Tury zapisów | `/api/admin/rounds` |

Obsługiwane metody: `GET` (lista), `GET /{id}`, `POST`, `PUT /{id}` i `DELETE /{id}`. Listy mają stronicowanie i sortowanie, np. `GET /api/admin/courses?page=0&size=20&sort=name,desc`.

Przykład utworzenia grupy:

```http
POST /api/admin/groups
Content-Type: application/json

{
  "courseId": 1,
  "lecturer": "Anna Nowak",
  "dayOfWeek": "TUESDAY",
  "startTime": "10:15",
  "endTime": "11:45",
  "room": "204",
  "capacity": 15
}
```

Odpowiedź `201 Created`:

```json
{
  "id": 205,
  "courseId": 1,
  "courseName": "Algorytmy I",
  "lecturer": "Anna Nowak",
  "dayOfWeek": "TUESDAY",
  "startTime": "10:15:00",
  "endTime": "11:45:00",
  "room": "204",
  "capacity": 15,
  "taken": 0
}
```

### Błędy

Błędy mają format `application/problem+json` z polem `code`:

```json
{
  "title": "Not Found",
  "status": 404,
  "detail": "Course 999 not found",
  "code": "NOT_FOUND"
}
```

| Kod | Status | Kiedy |
|---|---|---|
| `VALIDATION_ERROR` | 400 | błędne pola w żądaniu, lista w polu `errors` |
| `INVALID_SORT` | 400 | sortowanie po nieznanym polu |
| `NOT_FOUND` | 404 | zasób nie istnieje |
| `DATA_CONFLICT` | 409 | konflikt z danymi w bazie, np. zajęta nazwa przedmiotu |
| `CAPACITY_BELOW_TAKEN` | 409 | nowy limit grupy mniejszy niż liczba zajętych miejsc |

## Uruchomienie

Wymagania: JDK 25 i działający Docker.

```bash
docker compose up -d
./mvnw spring-boot:run
```

Na Windowsie zamiast `./mvnw` użyj `./mvnw.cmd`.

Sprawdzenie, czy aplikacja działa i łączy się z bazą:

```bash
curl http://localhost:8080/actuator/health
```

W odpowiedzi powinno być `"status":"UP"`.

### Dane testowe

Start z profilem `seed` wypełnia bazę danymi: 2000 studentów, 50 przedmiotów, ok. 200 grup i jedna aktywna tura zapisów (30 dni).

```bash
./mvnw spring-boot:run "-Dspring-boot.run.profiles=seed"
```

Jeśli w bazie są już studenci, seed niczego nie zmienia. Żeby zacząć od nowa, usuń bazę razem z danymi i utwórz ją ponownie:

```bash
docker compose down -v
docker compose up -d
```

## Testy

```bash
./mvnw verify
```

- **Jednostkowe** (JUnit, Mockito) sprawdzają klasy z własną logiką, bez Springa i bazy.
- **Integracyjne** wywołują API na prawdziwym PostgreSQL w kontenerze (Testcontainers), więc sprawdzają też migracje i ograniczenia w bazie. Potrzebują działającego Dockera, ale nie `docker compose up`.

GitHub Actions uruchamia to samo polecenie przy każdym pushu i pull requeście.

## Struktura projektu

Kod jest podzielony według funkcji, a nie warstw. Każdy pakiet ma własną encję i repozytorium, a pakiety z gotowym API także serwis, kontroler i DTO.

```text
src/main/java/pl/bl3jzi/kampus
├── student/      studenci
├── course/       przedmioty
├── group/        grupy zajęciowe
├── round/        tury zapisów
├── enrollment/   zapisy (na razie encja i repozytorium)
├── seed/         dane testowe, tylko w profilu seed
└── common/       wspólna obsługa błędów
```

## Decyzje projektowe

Najważniejsze decyzje z uzasadnieniem i alternatywami są w [dzienniku decyzji](docs/decisions.md). W skrócie:

- **Reguł, których złamanie psuje dane, pilnuje też baza**, a nie tylko serwis.
- **Schemat zmieniają tylko migracje Flyway.** Hibernate jedynie sprawdza, czy encje do niego pasują.
- **Dane testowe trafiają do bazy paczkami** (`JdbcTemplate.batchUpdate`), a nie wiersz po wierszu, więc seed trwa ułamek sekundy.
- **Wartości trafiają do SQL tylko jako parametry**, co chroni przed SQL injection.

Świadome uproszczenie: projekt nie ma logowania, więc ścieżki `/api/admin` nie są chronione.

## Status

- [x] Setup: Spring Boot, PostgreSQL w Dockerze, Flyway, Testcontainers
- [x] Schemat bazy w migracjach Flyway
- [x] CRUD: studenci, przedmioty, grupy, tury zapisów
- [x] Dane testowe i CI
- [ ] Zapisy z regułami R1–R4
- [ ] Test współbieżności i strategie blokowania
- [ ] Idempotencja i testy obciążeniowe (k6)
- [ ] Dokumentacja API (Swagger)
