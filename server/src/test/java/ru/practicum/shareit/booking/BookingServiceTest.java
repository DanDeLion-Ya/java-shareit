package ru.practicum.shareit.booking;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.dto.BookingCreateDto;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.comment.CommentRepository;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequestRepository;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class BookingServiceTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private ItemRequestRepository itemRequestRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemService itemService;

    @Autowired
    private EntityManager entityManager;

    private User owner;
    private User booker;
    private Item item;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        bookingRepository.deleteAll();
        itemRepository.deleteAll();
        itemRequestRepository.deleteAll();
        userRepository.deleteAll();

        entityManager.flush();
        entityManager.clear();

        owner = userRepository.save(User.builder()
                .name("Яша")
                .email("Yasha@mail.ru")
                .build());

        booker = userRepository.save(User.builder()
                .name("Бронировщик>")
                .email("booker@mail.ru")
                .build());

        ItemDto itemDto = ItemDto.builder()
                .name("Супердрель")
                .description("Суперинструмент")
                .available(true)
                .build();

        item = itemService.saveItem(owner.getId(), itemDto);
    }

    @Test
    void createBooking_shouldCreateBookingWithWaitingStatus() {
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(5);

        BookingCreateDto bookingCreatedto = new BookingCreateDto();
        bookingCreatedto.setItemId(item.getId());
        bookingCreatedto.setStart(start);
        bookingCreatedto.setEnd(end);

        BookingDto created = bookingService.createBooking(booker.getId(), bookingCreatedto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getStatus()).isEqualTo(Status.WAITING);
        assertThat(created.getItem().getId()).isEqualTo(item.getId());
        assertThat(created.getBooker().getId()).isEqualTo(booker.getId());
    }

    @Test
    void approveBooking_shouldApproveBooking() {
        Booking booking = saveBooking(LocalDateTime.now().plusDays(1),
                                        LocalDateTime.now().plusDays(5));

        BookingDto approved = bookingService.approveBooking(owner.getId(),
                booking.getId(),
                true);

        assertThat(approved.getStatus()).isEqualTo(Status.APPROVED);
        assertThat(bookingRepository.findById(booking.getId()).orElseThrow().getStatus())
                .isEqualTo(Status.APPROVED);
    }

    @Test
    void getBookingById_shouldReturnBooking() {
        Booking booking = saveBooking(LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(5));

        BookingDto found = bookingService.getBookingById(booker.getId(), booking.getId());

        assertThat(found.getId()).isEqualTo(booking.getId());
        assertThat(found.getItem().getId()).isEqualTo(item.getId());
        assertThat(found.getBooker().getId()).isEqualTo(booker.getId());
    }

    @Test
    void getAllBookingsByUser_shouldReturnBookerBookings() {
        saveBooking(LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(5));

        saveBooking(LocalDateTime.now().plusDays(5),
                LocalDateTime.now().plusDays(10));

        List<BookingDto> bookings = bookingService.getAllBookingsByUser(booker.getId(), State.ALL);

        assertThat(bookings).hasSize(2);
    }

    @Test
    void getAllBookingsByOwner_shouldReturnOwnerBookings() {
        saveBooking(LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(5));

        List<BookingDto> bookings = bookingService.getAllBookingsByOwner(owner.getId(), State.ALL);

        assertThat(bookings).hasSize(1);
        assertThat(bookings.get(0).getItem().getId()).isEqualTo(item.getId());
    }

    private Booking saveBooking(LocalDateTime start, LocalDateTime end) {
        return bookingRepository.save(Booking.builder()
                .start(start)
                .end(end)
                .item(item)
                .booker(booker)
                .status(Status.WAITING)
                .build());
    }
}