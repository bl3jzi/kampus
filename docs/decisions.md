# Dziennik decyzji

## 2026-12-11: Reguła 2 pilnowana przez bazę

Regułę „najwyżej jedna grupa z przedmiotu na studenta” wymuszam w bazie, a nie tylko w serwisie. Dodałem do `enrollments` kolumnę `course_id` i ograniczenie `UNIQUE (student_id, course_id)`. To kontrolowana denormalizacja, bo przedmiot da się odczytać z grupy. Żeby `course_id` w zapisie nie rozjechał się z przedmiotem grupy, `class_groups` ma `UNIQUE (id, course_id)`, a `enrollments` złożony klucz obcy `(group_id, course_id)`. Alternatywą było sprawdzanie tylko w serwisie, ale błąd w kodzie albo dwa równoczesne żądania tego samego studenta mogłyby wtedy zapisać go do dwóch grup, a baza by tego nie zauważyła.

## 2026-12-11: Maven zamiast Gradle

Do budowania projektu wybrałem Maven. Alternatywą był Gradle, który bywa szybszy przy dużych projektach i pozwala pisać konfigurację w kodzie. Mój projekt jest mały, ma jeden moduł i typowe zależności, więc nie potrzebuję tego, co Gradle daje ponad Maven. To projekt do nauki, dlatego wolałem prostsze narzędzie i skupienie się na bazie i współbieżności. `pom.xml` jest dłuższy, ale opisuje projekt według stałego schematu i łatwo go czytać.

## 2026-12-11: Pakiety według funkcji

Kod dzielę na pakiety według funkcji (`student`, `course`, `group`, `round`, `enrollment`), a wspólne rzeczy trzymam w `common`. Alternatywą był podział na warstwy: `controllers`, `services`, `repositories`. Mój podział jest bardziej przejrzysty, bo wszystko o jednej funkcji leży w jednym miejscu. Przykład: przy dodawaniu `PUT` dla przedmiotów pracowałem na `Course`, `CourseService`, `CourseController` i `CreateCourseRequest`, a wszystkie są w pakiecie `course`. Przy warstwach szukałbym ich w kilku różnych pakietach.

## 2026-12-11: Flyway i ddl-auto: validate

Schemat bazy zmieniam tylko migracjami Flyway, a Hibernate z `ddl-auto: validate` sprawdza przy starcie, czy encje do niego pasują. Alternatywą było `ddl-auto: update`, przy którym Hibernate sam zmienia tabele. Jest wygodne na początku, ale nie zostawia historii zmian, nie usuwa starych kolumn i nie odtworzy wszystkich moich ograniczeń, na przykład indeksu na `lower(email)`. Z migracjami każda baza, lokalna i testowa, powstaje z tych samych plików SQL.

## 2026-12-11: ON DELETE

Usunięcie przedmiotu usuwa jego grupy (`CASCADE`), bo grupa bez przedmiotu nie ma sensu. Grupy i studenta, którzy mają zapisy, nie da się usunąć (`RESTRICT`), więc przedmiotu z zapisami też nie. Przy studencie najpierw miałem `CASCADE`, ale test pokazał, że zapis znika, a licznik `taken` w grupie zostaje za wysoki. Alternatywą był trigger poprawiający `taken`, ale ukrywałby logikę w bazie i dublował to, co robi wypis. Teraz zapis znika tylko przez wypis, który zmniejszy też licznik.

## 2026-12-23: Ścieżki API z podziałem na role

Endpointy dziekanatu są pod `/api/admin/...`, a studenta pod `/api/...`. Alternatywą były krótsze ścieżki bez podziału, na przykład `/courses`. Wybrałem podział, bo od razu widać, kto korzysta z endpointu. Projekt nie ma logowania, więc sam prefiks niczego nie chroni, ale później łatwo byłoby zabezpieczyć całe `/api/admin/**` jedną regułą.

## 2026-12-23: Dzień tygodnia jako enum

W encji grupy dzień tygodnia to `DayOfWeek`, a w bazie liczba od 1 do 7. Zamienia je mały konwerter JPA. Alternatywą był zwykły `Integer`, ale wtedy kod przyjąłby też 9, a liczba 3 nic nie mówi przy czytaniu. Konwerter jest potrzebny, bo JPA domyślnie numeruje enumy od 0, więc poniedziałek złamałby `CHECK` w bazie.

## 2026-12-27: Wartości w SQL tylko jako parametry

Wartości przekazuję do bazy osobno od treści SQL: przez `?` w `JdbcTemplate` i przez parametry w JPA. Alternatywą było sklejanie tekstu zapytania, ale wtedy nazwisko O'Brien zepsułoby zapytanie, a ktoś mógłby wpisać w formularz własny SQL i baza by go wykonała (SQL injection). Sprawdziłem to na działającej aplikacji: `O'Brien` i tekst z `DROP TABLE` zapisują się jako zwykłe nazwiska. Nazw kolumn nie da się przekazać przez `?`, dlatego przy sortowaniu pilnuje ich Spring Data, a błędne pole daje 400 `INVALID_SORT`.

## 2026-12-27: Dane testowe przez JdbcTemplate.batchUpdate

Dane testowe wstawiam przez `JdbcTemplate.batchUpdate`, który wysyła wiersze do bazy paczkami. Alternatywą było `saveAll()` z ustawieniem `hibernate.jdbc.batch_size`, ale przy moich encjach ono nie działa. Mają `GenerationType.IDENTITY`, więc id nadaje baza dopiero przy `INSERT`, a Hibernate potrzebuje go od razu i bez żadnego błędu wyłącza paczki. Zmierzyłem wstawianie 2000 studentów na laptopie: `save()` w pętli trwało 2,2–3,3 s, `saveAll()` z `batch_size=50` 0,9–1,3 s, a `batchUpdate` 0,03–0,06 s. Mogłem też zmienić `IDENTITY` na `SEQUENCE`, ale to nowa migracja i zmiana encji tylko dla danych testowych. Kosztem mojego wyboru jest ręcznie pisany SQL, którego kompilator nie sprawdza.
