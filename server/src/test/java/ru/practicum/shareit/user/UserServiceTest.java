package ru.practicum.shareit.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.comment.CommentRepository;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.request.ItemRequestRepository;
import ru.practicum.shareit.user.dto.UserUpdateDto;
import ru.practicum.shareit.user.model.User;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
public class UserServiceTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private ItemRequestRepository itemRequestRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        bookingRepository.deleteAll();
        itemRepository.deleteAll();
        itemRequestRepository.deleteAll();
        userRepository.deleteAll();

        user = User.builder()
                .name("Яша")
                .email("Yasha@mail.ru")
                .build();
    }

    @Test
    void saveUser_shouldSaveAndReturnWithId() {
        User saved = userService.saveUser(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Яша");
        assertThat(saved.getEmail()).isEqualTo("Yasha@mail.ru");
        assertThat(userRepository.findById(saved.getId())).isPresent();
    }

    @Test
    void savedUser_shouldThrowWhenEmailExists() {
        userService.saveUser(user);

        User user2 = User.builder()
                .name("Ян")
                .email("Yasha@mail.ru")
                .build();

        assertThatThrownBy(() -> userService.saveUser(user2)).isInstanceOf(ConflictException.class);
    }

    @Test
    void findById_shouldReturnSavedUser() {
        User saved = userService.saveUser(user);
        User found = userService.findById(saved.getId());

        assertThat(found.getId()).isEqualTo(saved.getId());
        assertThat(found.getName()).isEqualTo("Яша");
        assertThat(found.getEmail()).isEqualTo("Yasha@mail.ru");
    }

    @Test
    void findById_shouldThrowWhenUserNotFound() {
        Long user2_id = 100500L;

        assertThatThrownBy(() -> userService.findById(user2_id))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void findAllUsers_shouldReturnSavedAllUsers() {
        User user2 = User.builder()
                .name("Тимон")
                .email("timon@mail.ru")
                .build();

        User user3 = User.builder()
                .name("Пумба")
                .email("pumba@mail.ru")
                .build();

        userService.saveUser(user);
        userService.saveUser(user2);
        userService.saveUser(user3);

        List<User> users = userService.findAllUsers();

        assertThat(users).hasSize(3);
        assertThat(users).extracting(user -> user.getEmail())
                .containsExactlyInAnyOrder("Yasha@mail.ru", "timon@mail.ru", "pumba@mail.ru");
    }

    @Test
    void updateUser_shouldUpdateNameAndEmail() {
        userService.saveUser(user);

        UserUpdateDto userDto = new UserUpdateDto("Невероятный Яшка", "incredibleyashk@mail.ru");

        User updated = userService.updateUser(user.getId(), userDto);

        assertThat(updated.getName()).isEqualTo("Невероятный Яшка");
        assertThat(updated.getEmail()).isEqualTo("incredibleyashk@mail.ru");
        assertThat(userRepository.findById(user.getId())).isPresent();
    }

    @Test
    void updateUser_shouldThrowWhenUserNotFound() {
        UserUpdateDto userUpdateDto = new UserUpdateDto("Ибрагим", "ibragim@mail.ru");

        assertThatThrownBy(() -> userService.updateUser(100500L, userUpdateDto))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void updateUser_shouldThrowWhenEmailAlreadyUsedByAnotherUser() {
        User saved = userService.saveUser(user);

        User otherUser = userService.saveUser(User.builder()
                .name("Тимон")
                .email("timon@mail.ru")
                .build());

        UserUpdateDto userUpdateDto = new UserUpdateDto("Артур", saved.getEmail());

        assertThatThrownBy(() -> userService.updateUser(otherUser.getId(), userUpdateDto))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void updateUser_shouldUpdateOnlyName() {
        userService.saveUser(user);

        User updated = userService.updateUser(user.getId(), new UserUpdateDto("Тутунхамон", null));

        assertThat(updated.getName()).isEqualTo("Тутунхамон");
        assertThat(updated.getEmail()).isEqualTo("Yasha@mail.ru");
    }

    @Test
    void updateUser_shouldUpdateOnlyEmail() {
        userService.saveUser(user);

        User updated = userService.updateUser(user.getId(), new UserUpdateDto(null, "neo@mail.ru"));

        assertThat(updated.getName()).isEqualTo("Яша");
        assertThat(updated.getEmail()).isEqualTo("neo@mail.ru");
    }

    @Test
    void deleteUser_shouldDeleteExistingUser() {
        userService.saveUser(user);

        userService.deleteUser(user.getId());

        assertThat(userRepository.findById(user.getId())).isEmpty();
    }

    @Test
    void deleteUser_shouldThrowWhenUserNotFound() {
        assertThatThrownBy(() -> userService.deleteUser(999L))
                .isInstanceOf(NotFoundException.class);
    }
}