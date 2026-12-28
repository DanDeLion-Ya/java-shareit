package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.item.dto.ItemDto;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class ItemDtoJsonTest {

    @Autowired
    private JacksonTester<ItemDto> json;

    @Test
    void testDeserialize() throws Exception {
        String content = """
                {
                  "name": "Дрель",
                  "description": "Инструмент",
                  "available": true
                }
                """;

        ItemDto itemDto = json.parseObject(content);

        assertThat(itemDto.getName()).isEqualTo("Дрель");
        assertThat(itemDto.getDescription()).isEqualTo("Инструмент");
        assertThat(itemDto.getAvailable()).isTrue();
    }
}