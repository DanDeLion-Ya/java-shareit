package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.user.model.User;

import static org.assertj.core.api.Assertions.assertThat;

public class ItemMapperTest {
    private ItemMapper itemMapper = new ItemMapper();

    @Test
    void testToDto_withRequest() {
        User user = User.builder()
                .id(15L)
                .name("Яша")
                .email("yasha@mail.ru")
                .build();

        ItemRequest request = ItemRequest.builder()
                .id(3L)
                .build();

        Item item = Item.builder()
                .id(5L)
                .name("Молоток")
                .description("Обычный металлический молоток с гвоздодёром")
                .available(true)
                .owner(user)
                .request(request)
                .build();

        ItemDto itemDto = itemMapper.toDto(item);

        assertThat(itemDto).isNotNull();
        assertThat(itemDto.getId()).isEqualTo(5L);
        assertThat(itemDto.getName()).isEqualTo("Молоток");
        assertThat(itemDto.getDescription()).isEqualTo("Обычный металлический молоток с гвоздодёром");
        assertThat(itemDto.getAvailable()).isTrue();
        assertThat(itemDto.getComments()).isNull();
        assertThat(itemDto.getRequestId()).isEqualTo(request.getId());
    }

    @Test
    void testToDto_withoutRequest() {
        User user = User.builder()
                .id(15L)
                .name("Яша")
                .email("yasha@mail.ru")
                .build();

        Item item = Item.builder()
                .id(5L)
                .name("Молоток")
                .description("Обычный металлический молоток с гвоздодёром")
                .available(true)
                .owner(user)
                .request(null)
                .build();

        ItemDto itemDto = itemMapper.toDto(item);

        assertThat(itemDto).isNotNull();
        assertThat(itemDto.getId()).isEqualTo(5L);
        assertThat(itemDto.getName()).isEqualTo("Молоток");
        assertThat(itemDto.getDescription()).isEqualTo("Обычный металлический молоток с гвоздодёром");
        assertThat(itemDto.getAvailable()).isTrue();
        assertThat(itemDto.getComments()).isNull();
        assertThat(itemDto.getRequestId()).isNull();
    }

    @Test
    void testToItem() {
        ItemDto itemDto = ItemDto.builder()
                .id(33L)
                .name("Молоток")
                .description("Молоток - ломовой инструмент")
                .available(true)
                .build();

        Item item = itemMapper.toItem(itemDto);

        assertThat(item).isNotNull();
        assertThat(item.getId()).isEqualTo(itemDto.getId());
        assertThat(item.getName()).isEqualTo("Молоток");
        assertThat(item.getDescription()).isEqualTo("Молоток - ломовой инструмент");
        assertThat(item.isAvailable()).isTrue();
        assertThat(item.getOwner()).isNull();
        assertThat(item.getRequest()).isNull();
    }
}