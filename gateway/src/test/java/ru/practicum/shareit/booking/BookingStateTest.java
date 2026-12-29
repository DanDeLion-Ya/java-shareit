package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.booking.dto.BookingState;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class BookingStateTest {

    @Autowired
    private JacksonTester<BookingState> json;

    @Test
    void testFromWaiting() {
        Optional<BookingState> state = BookingState.from("waiting");

        assertThat(state).isPresent();
        assertThat(state.get()).isEqualTo(BookingState.WAITING);
    }

    @Test
    void testDeserialize() throws Exception {
        BookingState state = json.parseObject("\"WAITING\"");

        assertThat(state).isEqualTo(BookingState.WAITING);
    }
}