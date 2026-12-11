# Dziennik decyzji

## 2026-12-11: Reguła 2 pilnowana przez bazę

Regułę „najwyżej jedna grupa z przedmiotu na studenta” wymuszam w bazie, a nie tylko w serwisie. Dodałem do `enrollments` kolumnę `course_id` i ograniczenie `UNIQUE (student_id, course_id)`. To kontrolowana denormalizacja, bo przedmiot da się odczytać z grupy. Żeby `course_id` w zapisie nie rozjechał się z przedmiotem grupy, `class_groups` ma `UNIQUE (id, course_id)`, a `enrollments` złożony klucz obcy `(group_id, course_id)`. Alternatywą było sprawdzanie tylko w serwisie, ale błąd w kodzie albo dwa równoczesne żądania tego samego studenta mogłyby wtedy zapisać go do dwóch grup, a baza by tego nie zauważyła.
