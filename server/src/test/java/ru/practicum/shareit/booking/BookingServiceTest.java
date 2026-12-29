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
import ru.practicum.shareit.exception.BadRequestException;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
    private BookingCreateDto bookingCreateDto;

    private LocalDateTime start;
    private LocalDateTime end;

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
                .name("Бронировщик")
                .email("booker@mail.ru")
                .build());

        ItemDto itemDto = ItemDto.builder()
                .name("Супердрель")
                .description("Суперинструмент")
                .available(true)
                .build();

        item = itemService.saveItem(owner.getId(), itemDto);

        start = LocalDateTime.now().plusDays(10);
        end = LocalDateTime.now().plusDays(15);

        bookingCreateDto = new BookingCreateDto();
        bookingCreateDto.setItemId(item.getId());
        bookingCreateDto.setStart(start);
        bookingCreateDto.setEnd(end);
    }

    @Test
    void createBooking_shouldCreateBookingWithWaitingStatus() {
        BookingDto created = bookingService.createBooking(booker.getId(), bookingCreateDto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getStatus()).isEqualTo(Status.WAITING);
        assertThat(created.getItem().getId()).isEqualTo(item.getId());
        assertThat(created.getBooker().getId()).isEqualTo(booker.getId());
    }

    @Test
    void createBooking_shouldThrowWhenItemNotFound() {
        bookingCreateDto.setItemId(100500L);

        assertThatThrownBy(() -> bookingService.createBooking(booker.getId(), bookingCreateDto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void createBooking_shouldThrowWhenUserNotFound() {
        assertThatThrownBy(() -> bookingService.createBooking(100500L, bookingCreateDto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void createBooking_shouldThrowWhenOwnerBooksOwnItem() {
        assertThatThrownBy(() -> bookingService.createBooking(owner.getId(), bookingCreateDto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void createBooking_shouldThrowWhenItemNotAvailable() {
        item.setAvailable(false);
        itemRepository.save(item);

        assertThatThrownBy(() -> bookingService.createBooking(booker.getId(), bookingCreateDto))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void createBooking_shouldThrowWhenStartInPast() {
        start = LocalDateTime.now().minusDays(5);
        bookingCreateDto.setStart(start);

        assertThatThrownBy(() -> bookingService.createBooking(booker.getId(), bookingCreateDto))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void createBooking_shouldThrowWhenStartAfterEnd() {
        bookingCreateDto.setStart(end.plusDays(1));

        assertThatThrownBy(() -> bookingService.createBooking(booker.getId(), bookingCreateDto))
                .isInstanceOf(BadRequestException.class);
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
    void approveBooking_shouldRejectBooking() {
        Booking booking = saveBooking(start, end);

        BookingDto rejected = bookingService.approveBooking(owner.getId(), booking.getId(), false);

        assertThat(rejected.getStatus()).isEqualTo(Status.REJECTED);
    }

    @Test
    void approveBooking_shouldThrowWhenBookingNotFound() {
        assertThatThrownBy(() -> bookingService.approveBooking(owner.getId(), 100500L, true))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void approveBooking_shouldThrowWhenUserIsNotOwner() {
        Booking booking = saveBooking(start, end);

        assertThatThrownBy(() -> bookingService.approveBooking(booker.getId(), booking.getId(), true))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void approveBooking_shouldThrowWhenAlreadyProcessed() {
        Booking booking = saveBooking(start, end);
        bookingService.approveBooking(owner.getId(), booking.getId(), true);

        assertThatThrownBy(() -> bookingService.approveBooking(owner.getId(), booking.getId(), true))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void getBookingById_shouldReturnBookingForItemOwner() {
        Booking booking = saveBooking(start, end);

        BookingDto found = bookingService.getBookingById(owner.getId(), booking.getId());

        assertThat(found.getId()).isEqualTo(booking.getId());
    }

    @Test
    void getBookingById_shouldReturnBooking() {
        Booking booking = saveBooking(start, end);

        BookingDto found = bookingService.getBookingById(booker.getId(), booking.getId());

        assertThat(found.getId()).isEqualTo(booking.getId());
        assertThat(found.getItem().getId()).isEqualTo(item.getId());
        assertThat(found.getBooker().getId()).isEqualTo(booker.getId());
    }

    @Test
    void getBookingById_shouldThrowWhenBookingNotFound() {
        assertThatThrownBy(() -> bookingService.getBookingById(booker.getId(), 100500L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getBookingById_shouldThrowWhenUserIsAnotherUser() {
        Booking booking = saveBooking(start, end);

        User anotherUser = userRepository.save(User.builder()
                .name("Злодей")
                .email("mrzlodey@mail.ru")
                .build());

        assertThatThrownBy(() -> bookingService.getBookingById(anotherUser.getId(), booking.getId()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAllBookingsByUser_shouldReturnBookerBookings() {
        saveBooking(start, end);

        saveBooking(LocalDateTime.now().plusDays(20),
                LocalDateTime.now().plusDays(30));

        List<BookingDto> bookings = bookingService.getAllBookingsByUser(booker.getId(), State.ALL);

        assertThat(bookings).hasSize(2);
    }

    @Test
    void getAllBookingsByUser_shouldThrowWhenUserNotFound() {
        assertThatThrownBy(() -> bookingService.getAllBookingsByUser(100500L, State.ALL))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAllBookingsByUser_shouldFilterByState() {
        Booking pastBooking = saveBooking(LocalDateTime.now().minusDays(10), LocalDateTime.now().minusDays(5));
        pastBooking.setStatus(Status.APPROVED);
        bookingRepository.save(pastBooking);

        Booking currentBooking = saveBooking(LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
        currentBooking.setStatus(Status.APPROVED);
        bookingRepository.save(currentBooking);

        Booking futureBooking = saveBooking(LocalDateTime.now().plusDays(10), LocalDateTime.now().plusDays(15));

        Booking rejectedBooking = saveBooking(LocalDateTime.now().plusDays(20), LocalDateTime.now().plusDays(25));
        rejectedBooking.setStatus(Status.REJECTED);
        bookingRepository.save(rejectedBooking);

        assertThat(bookingService.getAllBookingsByUser(booker.getId(), State.ALL)).hasSize(4);
        assertThat(bookingService.getAllBookingsByUser(booker.getId(), null)).hasSize(4);

        assertThat(bookingService.getAllBookingsByUser(booker.getId(), State.CURRENT))
                .extracting(b -> b.getId())
                .containsExactly(currentBooking.getId());

        assertThat(bookingService.getAllBookingsByUser(booker.getId(), State.PAST))
                .extracting(b -> b.getId())
                .containsExactly(pastBooking.getId());

        assertThat(bookingService.getAllBookingsByUser(booker.getId(), State.FUTURE))
                .extracting(b -> b.getId())
                .containsExactlyInAnyOrder(futureBooking.getId(), rejectedBooking.getId());

        assertThat(bookingService.getAllBookingsByUser(booker.getId(), State.WAITING))
                .extracting(b -> b.getId())
                .containsExactly(futureBooking.getId());

        assertThat(bookingService.getAllBookingsByUser(booker.getId(), State.REJECTED))
                .extracting(b -> b.getId())
                .containsExactly(rejectedBooking.getId());
    }

    @Test
    void getAllBookingsByOwner_shouldReturnOwnerBookings() {
        saveBooking(LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(5));

        List<BookingDto> bookings = bookingService.getAllBookingsByOwner(owner.getId(), State.ALL);

        assertThat(bookings).hasSize(1);
        assertThat(bookings.get(0).getItem().getId()).isEqualTo(item.getId());
    }

    @Test
    void getAllBookingsByOwner_shouldThrowWhenUserNotFound() {
        assertThatThrownBy(() -> bookingService.getAllBookingsByOwner(100500L, State.ALL))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAllBookingsByOwner_shouldFilterByState() {
        Booking pastBooking = saveBooking(LocalDateTime.now().minusDays(10), LocalDateTime.now().minusDays(5));
        pastBooking.setStatus(Status.APPROVED);
        bookingRepository.save(pastBooking);

        Booking currentBooking = saveBooking(LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
        currentBooking.setStatus(Status.APPROVED);
        bookingRepository.save(currentBooking);

        Booking futureBooking = saveBooking(LocalDateTime.now().plusDays(10), LocalDateTime.now().plusDays(15));

        Booking rejectedBooking = saveBooking(LocalDateTime.now().plusDays(20), LocalDateTime.now().plusDays(25));
        rejectedBooking.setStatus(Status.REJECTED);
        bookingRepository.save(rejectedBooking);

        assertThat(bookingService.getAllBookingsByOwner(owner.getId(), State.ALL)).hasSize(4);
        assertThat(bookingService.getAllBookingsByOwner(owner.getId(), null)).hasSize(4);

        assertThat(bookingService.getAllBookingsByOwner(owner.getId(), State.CURRENT))
                .extracting(b -> b.getId())
                .containsExactly(currentBooking.getId());

        assertThat(bookingService.getAllBookingsByOwner(owner.getId(), State.PAST))
                .extracting(b -> b.getId())
                .containsExactly(pastBooking.getId());

        assertThat(bookingService.getAllBookingsByOwner(owner.getId(), State.FUTURE))
                .extracting(b -> b.getId())
                .containsExactlyInAnyOrder(futureBooking.getId(), rejectedBooking.getId());

        assertThat(bookingService.getAllBookingsByOwner(owner.getId(), State.WAITING))
                .extracting(b -> b.getId())
                .containsExactly(futureBooking.getId());

        assertThat(bookingService.getAllBookingsByOwner(owner.getId(), State.REJECTED))
                .extracting(b -> b.getId())
                .containsExactly(rejectedBooking.getId());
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