package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.item.ItemMapper;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class BookingMapperTest {

    private BookingMapper bookingMapper = new BookingMapper(new ItemMapper(), new UserMapper());

    @Test
    void toDto() {
        LocalDateTime start = LocalDateTime.now().plusDays(10);
        LocalDateTime end = LocalDateTime.now().plusDays(30);

        User booker = User.builder()
                .id(15L)
                .name("Яша")
                .email("yasha@mail.ru")
                .build();

        Item item = Item.builder()
                .id(5L)
                .name("Молоток")
                .available(true)
                .build();

        Booking booking = Booking.builder()
                .id(55L)
                .start(start)
                .end(end)
                .item(item)
                .booker(booker)
                .status(Status.WAITING)
                .build();

        BookingDto bookingDto = bookingMapper.toDto(booking);

        assertThat(bookingDto).isNotNull();
        assertThat(bookingDto.getId()).isEqualTo(55L);
        assertThat(bookingDto.getStart()).isEqualTo(start);
        assertThat(bookingDto.getEnd()).isEqualTo(end);
        assertThat(bookingDto.getItem().getId()).isEqualTo(5L);
        assertThat(bookingDto.getBooker().getId()).isEqualTo(15L);
        assertThat(bookingDto.getStatus()).isEqualTo(Status.WAITING);
    }
}

//@Id
//@GeneratedValue(strategy = GenerationType.IDENTITY)
//private Long id;
//
//@Column(name = "start_date", nullable = false)
//private LocalDateTime start;
//
//@Column(name = "end_date", nullable = false)
//private LocalDateTime end;
//
//@ManyToOne(fetch = FetchType.LAZY)
//@JoinColumn(name = "item_id", nullable = false)
//private Item item;
//
//@ManyToOne(fetch = FetchType.LAZY)
//@JoinColumn(name = "booker_id", nullable = false)
//private User booker;
//
//@Enumerated(EnumType.STRING)
//@Column(nullable = false)
//private Status status;


//public class BookingDto {
//    private Long id;
//    private LocalDateTime start;
//    private LocalDateTime end;
//    private ItemDto item;
//    private UserDto booker;
//    private Status status;
//}
