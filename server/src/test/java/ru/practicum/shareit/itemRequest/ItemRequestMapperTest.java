package ru.practicum.shareit.itemRequest;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequestMapper;
import ru.practicum.shareit.request.dto.ItemRequestCreateDto;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.dto.ItemResponseDto;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class ItemRequestMapperTest {

    private final ItemRequestMapper itemRequestMapper = new ItemRequestMapper();

    @Test
    void testToDto() {
        LocalDateTime created = LocalDateTime.of(2025, 6, 1, 12, 0);

        ItemRequest itemRequest = ItemRequest.builder()
                .id(5L)
                .description("Нужна крепкая лопата")
                .created(created)
                .build();

        ItemRequestDto result = itemRequestMapper.toDto(itemRequest);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(5L);
        assertThat(result.getDescription()).isEqualTo("Нужна крепкая лопата");
        assertThat(result.getCreated()).isEqualTo(created);
    }

    @Test
    void testToItemRequest() {
        ItemRequestCreateDto itemRequestCreateDto = ItemRequestCreateDto.builder()
                .description("Нужны джойстики")
                .build();

        ItemRequest request = itemRequestMapper.toItemRequest(itemRequestCreateDto);

        assertThat(request).isNotNull();
        assertThat(request.getId()).isNull();
        assertThat(request.getDescription()).isEqualTo("Нужны джойстики");
        assertThat(request.getCreated()).isNull();
    }

    @Test
    void testToItemResponse() {
        User user = User.builder()
                .id(15L)
                .name("Яша")
                .email("yasha@mail.ru")
                .build();

        Item item = Item.builder()
                .id(5L)
                .name("Молоток")
                .owner(user)
                .build();

        ItemResponseDto response = itemRequestMapper.toItemResponse(item);

        assertThat(response).isNotNull();
        assertThat(response.getItemId()).isEqualTo(5L);
        assertThat(response.getName()).isEqualTo("Молоток");
        assertThat(response.getOwnerId()).isEqualTo(user.getId());
    }
}