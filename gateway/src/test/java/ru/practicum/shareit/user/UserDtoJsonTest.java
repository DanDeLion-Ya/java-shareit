package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.user.dto.UserDto;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class UserDtoJsonTest {

    @Autowired
    private JacksonTester<UserDto> json;

    @Test
    void testDeserialize() throws Exception {
        String content = """
                {
                  "name": "Яша",
                  "email": "yasha@mail.ru"
                }
                """;

        UserDto userDto = json.parseObject(content);

        assertThat(userDto.getName()).isEqualTo("Яша");
        assertThat(userDto.getEmail()).isEqualTo("yasha@mail.ru");
    }
}