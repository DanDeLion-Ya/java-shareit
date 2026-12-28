package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.booking.dto.BookingCreateDto;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class BookingCreateDtoJsonTest {

    @Autowired
    private JacksonTester<BookingCreateDto> json;

    @Test
    void testDeserialize() throws Exception {
        String content = """
                {
                  "itemId": 1,
                  "start": "2030-01-01T10:00:00",
                  "end": "2030-01-05T10:00:00"
                }
                """;

        BookingCreateDto bookingCreateDto = json.parseObject(content);

        assertThat(bookingCreateDto.getItemId()).isEqualTo(1L);
        assertThat(bookingCreateDto.getStart())
                .isEqualTo(LocalDateTime.of(2030, 1, 1, 10, 0));
        assertThat(bookingCreateDto.getEnd())
                .isEqualTo(LocalDateTime.of(2030, 1, 5, 10, 0));
    }

    @Test
    void testSerialize() throws Exception {
        BookingCreateDto bookingCreateDto = new BookingCreateDto();
        bookingCreateDto.setItemId(1L);
        bookingCreateDto.setStart(LocalDateTime.of(2030, 1, 1, 10, 0));
        bookingCreateDto.setEnd(LocalDateTime.of(2030, 1, 5, 10, 0));

        var result = json.write(bookingCreateDto);

        assertThat(result).hasJsonPathValue("$.start");
        assertThat(result).extractingJsonPathStringValue("$.start")
                .isEqualTo("2030-01-01T10:00:00");
        assertThat(result).extractingJsonPathNumberValue("$.itemId").isEqualTo(1);
    }
}
