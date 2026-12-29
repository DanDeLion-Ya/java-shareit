package ru.practicum.shareit.itemRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.comment.CommentRepository;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.request.ItemRequestRepository;
import ru.practicum.shareit.request.ItemRequestService;
import ru.practicum.shareit.request.dto.ItemRequestCreateDto;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.model.User;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
public class ItemRequestServiceTest {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ItemRequestRepository itemRequestRepository;

    @Autowired
    private ItemRequestService itemRequestService;

    @Autowired
    private ItemService itemService;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    private User owner;
    private User requester;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        bookingRepository.deleteAll();
        itemRepository.deleteAll();
        itemRequestRepository.deleteAll();
        userRepository.deleteAll();

        owner = userRepository.save(User.builder()
                .name("Яша")
                .email("Yasha@mail.ru")
                .build());

        requester = userRepository.save(User.builder()
                .name("Запроситель")
                .email("Vsezaproshu@mail.ru")
                .build()
        );
    }

    @Test
    void create_shouldSaveRequest() {
        ItemRequestCreateDto itemRequestCreateDto = ItemRequestCreateDto.builder()
                .description("Нужна СУПЕРДРЕЛЬ")
                .build();

        ItemRequestDto created = itemRequestService.create(requester.getId(), itemRequestCreateDto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getDescription()).isEqualTo("Нужна СУПЕРДРЕЛЬ");
        assertThat(created.getCreated()).isNotNull();
        assertThat(created.getItems()).isEmpty();
    }

    @Test
    void create_shouldThrowWhenUserNotFound() {
        ItemRequestCreateDto itemRequestCreateDto = ItemRequestCreateDto.builder()
                .description("Нужна СУПЕРДРЕЛЬ")
                .build();

        assertThatThrownBy(() -> itemRequestService.create(100500L, itemRequestCreateDto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getMyItemRequest_shouldReturnRequesterRequests() {
        ItemRequestCreateDto itemRequestCreateDto1 = ItemRequestCreateDto.builder()
                .description("Нужна СУПЕРДРЕЛЬ")
                .build();

        ItemRequestCreateDto itemRequestCreateDto2 = ItemRequestCreateDto.builder()
                .description("Нужен Мьёльнир")
                .build();

        itemRequestService.create(requester.getId(), itemRequestCreateDto1);
        itemRequestService.create(requester.getId(), itemRequestCreateDto2);

        List<ItemRequestDto> requests = itemRequestService.getMyItemRequest(requester.getId());

        assertThat(requests).hasSize(2);
    }

    @Test
    void getMyItemRequest_shouldReturnEmptyWhenNoRequests() {
        assertThat(itemRequestService.getMyItemRequest(requester.getId())).isEmpty();
    }

    @Test
    void getMyItemRequest_shouldThrowWhenUserNotFound() {
        assertThatThrownBy(() -> itemRequestService.getMyItemRequest(100500L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAllItemRequest_shouldReturnAllRequests() {
        User requester2 = userRepository.save(User.builder()
                .name("Иван")
                .email("ivan@mail.ru")
                .build());

        User requester3 = userRepository.save(User.builder()
                .name("Родриго")
                .email("rodriges@mail.ru")
                .build());

        ItemRequestCreateDto itemRequestCreateDto1 = ItemRequestCreateDto.builder()
                .description("Нужна СУПЕРДРЕЛЬ")
                .build();

        ItemRequestCreateDto itemRequestCreateDto2 = ItemRequestCreateDto.builder()
                .description("Нужен Мьёльнир")
                .build();

        ItemRequestCreateDto itemRequestCreateDto3 = ItemRequestCreateDto.builder()
                .description("Нужен джойстик на ПС5")
                .build();

        ItemRequestCreateDto itemRequestCreateDto4 = ItemRequestCreateDto.builder()
                .description("Нужен миксер")
                .build();

        ItemRequestCreateDto itemRequestCreateDto5 = ItemRequestCreateDto.builder()
                .description("Нужен шаурме")
                .build();

        itemRequestService.create(requester.getId(), itemRequestCreateDto1);
        itemRequestService.create(requester.getId(), itemRequestCreateDto2);
        itemRequestService.create(requester3.getId(), itemRequestCreateDto3);
        itemRequestService.create(requester.getId(), itemRequestCreateDto4);
        itemRequestService.create(requester2.getId(), itemRequestCreateDto5);

        List<ItemRequestDto> requests = itemRequestService.getAllItemRequest(requester.getId());
        List<ItemRequestDto> requests2 = itemRequestService.getAllItemRequest(requester2.getId());
        List<ItemRequestDto> requests3 = itemRequestService.getAllItemRequest(requester3.getId());

        assertThat(requests).hasSize(2);
        assertThat(requests2).hasSize(4);
        assertThat(requests3).hasSize(4);
    }

    @Test
    void getAllItemRequest_shouldReturnEmptyWhenOnlyOwnRequests() {
        itemRequestService.create(requester.getId(),
                ItemRequestCreateDto.builder().description("Нужна СУПЕРДРЕЛЬ").build());

        assertThat(itemRequestService.getAllItemRequest(requester.getId())).isEmpty();
    }

    @Test
    void getAllItemRequest_shouldThrowWhenUserNotFound() {
        assertThatThrownBy(() -> itemRequestService.getAllItemRequest(100500L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getById_shouldReturnRequestWithItems() {
        ItemRequestCreateDto itemRequestCreateDto1 = ItemRequestCreateDto.builder()
                .description("Нужна СУПЕРДРЕЛЬ")
                .build();

        ItemRequestDto created = itemRequestService.create(requester.getId(), itemRequestCreateDto1);

        ItemDto itemDto = ItemDto.builder()
                .name("СУПЕРДРЕЛЬ")
                .description("Мощь")
                .available(true)
                .requestId(created.getId())
                .build();

        itemService.saveItem(owner.getId(), itemDto);

        ItemRequestDto found = itemRequestService.getById(requester.getId(), created.getId());

        assertThat(found.getId()).isEqualTo(created.getId());
        assertThat(found.getDescription()).isEqualTo("Нужна СУПЕРДРЕЛЬ");
        assertThat(found.getItems()).hasSize(1);
        assertThat(found.getItems().get(0).getName()).isEqualTo("СУПЕРДРЕЛЬ");
    }

    @Test
    void getById_shouldReturnEmptyItems() {
        ItemRequestDto created = itemRequestService.create(requester.getId(),
                ItemRequestCreateDto.builder().description("Нужна СУПЕРДРЕЛЬ").build());

        ItemRequestDto found = itemRequestService.getById(requester.getId(), created.getId());

        assertThat(found.getItems()).isEmpty();
    }

    @Test
    void getById_shouldThrowWhenRequestNotFound() {
        assertThatThrownBy(() -> itemRequestService.getById(requester.getId(), 100500L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getById_shouldThrowWhenUserNotFound() {
        ItemRequestDto created = itemRequestService.create(requester.getId(),
                ItemRequestCreateDto.builder().description("Нужна СУПЕРДРЕЛЬ").build());

        assertThatThrownBy(() -> itemRequestService.getById(100500L, created.getId()))
                .isInstanceOf(NotFoundException.class);
    }
}