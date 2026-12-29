package ru.practicum.shareit.item;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.Status;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.comment.dto.CommentDto;
import ru.practicum.shareit.comment.CommentRepository;
import ru.practicum.shareit.comment.dto.CommentTextDto;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.*;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequestRepository;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.UserService;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
public class ItemServiceTest {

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
    private UserService userService;

    private User owner;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        bookingRepository.deleteAll();
        itemRepository.deleteAll();
        itemRequestRepository.deleteAll();
        userRepository.deleteAll();

        User user = User.builder()
                .name("Яша")
                .email("Yasha@mail.ru")
                .build();

        owner = userRepository.save(user);
    }

    @Test
    void saveItem_shouldSaveAndReturnItem() {
        ItemDto itemDto = ItemDto.builder()
                .name("То — незнамо что")
                .description("Какая-то вещь с неизвестными функциями")
                .available(true)
                .build();

        Item saved = itemService.saveItem(owner.getId(), itemDto);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("То — незнамо что");
        assertThat(saved.getOwner().getId()).isEqualTo(owner.getId());
        assertThat(itemRepository.findById(saved.getId())).isPresent();
    }

    @Test
    void saveItem_shouldThrowWhenOwnerNotFound() {
        ItemDto itemDto = ItemDto.builder()
                .name("То — незнамо что")
                .description("Какая-то вещь с неизвестными функциями")
                .available(true)
                .build();

        assertThatThrownBy(() -> itemService.saveItem(100500L, itemDto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void saveItem_shouldThrowWhenRequestNotFound() {
        ItemDto dto = ItemDto.builder()
                .name("То — незнамо что")
                .description("Какая-то вещь с неизвестными функциями")
                .available(true)
                .requestId(100500L)
                .build();

        assertThatThrownBy(() -> itemService.saveItem(owner.getId(), dto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void findById_shouldReturnSavedItem() {
        ItemDto itemDto = ItemDto.builder()
                .name("То — незнамо что")
                .description("Какая-то вещь с неизвестными функциями")
                .available(true)
                .build();

        Item saved = itemService.saveItem(owner.getId(), itemDto);

        ItemDto found = itemService.findById(saved.getId(), saved.getOwner().getId());

        assertThat(found.getId()).isEqualTo(saved.getId());
        assertThat(found.getName()).isEqualTo("То — незнамо что");
        assertThat(found.getDescription()).isEqualTo("Какая-то вещь с неизвестными функциями");
        assertThat(found.getAvailable()).isTrue();
        assertThat(found.getComments()).isEmpty();
    }

    @Test
    void findById_shouldThrowWhenItemNotFound() {
        assertThatThrownBy(() -> itemService.findById(100500L, owner.getId()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void findById_shouldNotReturnBookingsForNonOwner() {
        ItemDto itemDto = ItemDto.builder()
                .name("То — незнамо что")
                .description("Какая-то вещь с неизвестными функциями")
                .available(true)
                .build();

        Item item = itemService.saveItem(owner.getId(), itemDto);

        User otherUser = userRepository.save(User.builder()
                .name("Другослав")
                .email("otherslav@mail.ru")
                .build());

        ItemDto found = itemService.findById(item.getId(), otherUser.getId());

        assertThat(found.getLastBooking()).isNull();
        assertThat(found.getNextBooking()).isNull();
    }

    @Test
    void updateItem_shouldReturnUpdatedItem() {
        ItemDto itemDto = ItemDto.builder()
                .name("То — незнамо что")
                .description("Какая-то вещь с неизвестными функциями")
                .available(true)
                .build();

        Item saved = itemService.saveItem(owner.getId(), itemDto);

        ItemUpdateDto itemUpdateDto = new ItemUpdateDto("Нечто",
                                                "Древняя древность, сами предтечи не знали что это",
                                                null);

        Item savedItemUpdate = itemService.updateItem(owner.getId(), saved.getId(), itemUpdateDto);

        assertThat(savedItemUpdate.getId()).isEqualTo(saved.getId());
        assertThat(savedItemUpdate.getName()).isEqualTo("Нечто");
        assertThat(savedItemUpdate.getDescription())
                .isEqualTo("Древняя древность, сами предтечи не знали что это");
        assertThat(savedItemUpdate.isAvailable()).isTrue();
        assertThat(itemRepository.findById(saved.getId())).isPresent();
    }

    @Test
    void updateItem_shouldThrowWhenNotOwner() {
        ItemDto itemDto = ItemDto.builder()
                .name("То — незнамо что")
                .description("Какая-то вещь с неизвестными функциями")
                .available(true)
                .build();

        ItemUpdateDto itemUpdateDto = new ItemUpdateDto("Нечто", null, null);

        Item item = itemService.saveItem(owner.getId(), itemDto);

        User other = userRepository.save(User.builder()
                .name("Другослав")
                .email("otherslav@mail.ru")
                .build());

        assertThatThrownBy(() -> itemService.updateItem(other.getId(), item.getId(), itemUpdateDto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void updateItem_shouldThrowWhenItemNotFound() {
        assertThatThrownBy(() -> itemService.updateItem(owner.getId(), 100500L,
                new ItemUpdateDto("Нечто", null, null)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void searchItems_shouldFindAvailableItemByDescription() {
        ItemDto itemDto1 = ItemDto.builder()
                .name("То — незнамо что")
                .description("Какая-то вещь с неизвестными функциями")
                .available(true)
                .build();

        ItemDto itemDto2 = ItemDto.builder()
                .name("Playstation10")
                .description("Приставка с 2 джойстиками и играми")
                .available(true)
                .build();

        ItemDto itemDto3 = ItemDto.builder()
                .name("Супердрель")
                .description("1 удар 4 дырки")
                .available(false)
                .build();

        itemService.saveItem(owner.getId(), itemDto1);
        itemService.saveItem(owner.getId(), itemDto2);
        itemService.saveItem(owner.getId(), itemDto3);

        List<ItemDto> items = itemService.searchItems("приставка");

        assertThat(items).hasSize(1);
        assertThat(items.get(0).getName()).isEqualTo("Playstation10");
        assertThat(items.get(0).getDescription()).containsIgnoringCase("приставка");
    }

    @Test
    void searchItems_shouldReturnEmptyForBlankText() {
        itemService.saveItem(owner.getId(), ItemDto.builder()
                .name("Супердрель")
                .description("Инструмент")
                .available(true)
                .build());

        assertThat(itemService.searchItems("")).isEmpty();
        assertThat(itemService.searchItems("   ")).isEmpty();
    }

    @Test
    void findItemsByOwnerId_shouldReturnOwnerItems() {
        ItemDto itemDto1 = ItemDto.builder()
                .name("То — незнамо что")
                .description("Какая-то вещь с неизвестными функциями")
                .available(true)
                .build();

        ItemDto itemDto2 = ItemDto.builder()
                .name("Playstation10")
                .description("Приставка с 2 джойстиками и играми")
                .available(true)
                .build();

        ItemDto itemDto3 = ItemDto.builder()
                .name("Супердрель")
                .description("1 удар 4 дырки")
                .available(false)
                .build();

        User user2 = User.builder()
                .name("Чудилка")
                .email("chudo-yudo@mail.ru")
                .build();

        User chudo = userRepository.save(user2);

        itemService.saveItem(chudo.getId(), itemDto1);
        itemService.saveItem(owner.getId(), itemDto2);
        itemService.saveItem(owner.getId(), itemDto3);

        List<ItemOwnerDto> items = itemService.findItemsByOwnerId(owner.getId());

        List<String> names = items.stream().map(item -> item.getName()).toList();

        assertThat(items).hasSize(2);
        assertThat(names).containsExactlyInAnyOrder("Playstation10", "Супердрель");
    }

    @Test
    void findItemsByOwnerId_shouldThrowWhenUserNotFound() {
        assertThatThrownBy(() -> itemService.findItemsByOwnerId(100500L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void addComment_shouldReturnSavedComment() {
        ItemDto itemDto = ItemDto.builder()
                .name("Супердрель")
                .description("1 удар 4 дырки")
                .available(false)
                .build();

        User booker = userRepository.save(User.builder()
                .name("Бронировщик")
                .email("booker@mail.ru")
                .build());

        Item item = itemService.saveItem(owner.getId(), itemDto);

        LocalDateTime now = LocalDateTime.now();

        bookingRepository.save(Booking.builder()
                        .start(now.minusDays(10))
                        .end(now.minusDays(5))
                        .item(item)
                        .booker(booker)
                        .status(Status.APPROVED)
                        .build());

        CommentDto commentDto = itemService.addComment(booker.getId(), item.getId(),
                new CommentTextDto("Норм работает, реально 4 дырки"));

        assertThat(commentDto.getId()).isNotNull();
        assertThat(commentDto.getText()).isEqualTo("Норм работает, реально 4 дырки");
        assertThat(commentDto.getAuthorName()).isEqualTo("Бронировщик");
        assertThat(commentDto.getCreated()).isNotNull();
    }
}


