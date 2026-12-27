package pl.bl3jzi.kampus.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import org.junit.jupiter.api.Test;
import org.springframework.dao.InvalidDataAccessApiUsageException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void rethrowsDataAccessErrorUnrelatedToSort() {
        // given
        InvalidDataAccessApiUsageException exception = new InvalidDataAccessApiUsageException("Missing parameter");

        // when
        Throwable thrown = catchThrowable(() -> handler.handleInvalidSort(exception));

        // then
        assertThat(thrown).isSameAs(exception);
    }
}
