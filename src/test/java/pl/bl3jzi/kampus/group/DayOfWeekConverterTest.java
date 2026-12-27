package pl.bl3jzi.kampus.group;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DayOfWeekConverterTest {

    private final DayOfWeekConverter converter = new DayOfWeekConverter();

    @ParameterizedTest
    @CsvSource({"MONDAY, 1", "SUNDAY, 7", ","})
    void convertsDayToNumber(DayOfWeek day, Integer number) {
        // when
        Integer converted = converter.convertToDatabaseColumn(day);

        // then
        assertThat(converted).isEqualTo(number);
    }

    @ParameterizedTest
    @CsvSource({"1, MONDAY", "7, SUNDAY", ","})
    void convertsNumberToDay(Integer number, DayOfWeek day) {
        // when
        DayOfWeek converted = converter.convertToEntityAttribute(number);

        // then
        assertThat(converted).isEqualTo(day);
    }
}
