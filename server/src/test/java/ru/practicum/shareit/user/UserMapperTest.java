package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.model.User;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    private final UserMapper userMapper = new UserMapper();

    @Test
    void testToDto() {
        User user = User.builder()
                .id(1L)
                .name("Яша")
                .email("yasha@mail.ru")
                .build();

        UserDto userDto = userMapper.toDto(user);

        assertThat(userDto.getId()).isEqualTo(1L);
        assertThat(userDto.getName()).isEqualTo("Яша");
        assertThat(userDto.getEmail()).isEqualTo("yasha@mail.ru");
    }

    @Test
    void testToUser() {
        UserDto userDto = UserDto.builder()
                .id(1L)
                .name("Яша")
                .email("yasha@mail.ru")
                .build();

        User user = userMapper.toUser(userDto);

        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getName()).isEqualTo("Яша");
        assertThat(user.getEmail()).isEqualTo("yasha@mail.ru");
    }
}