package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.comment.dto.CommentDto;
import ru.practicum.shareit.comment.dto.CommentTextDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemOwnerDto;
import ru.practicum.shareit.item.dto.ItemUpdateDto;
import ru.practicum.shareit.item.model.Item;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
@AutoConfigureMockMvc
@Import(ItemMapper.class)
public class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ItemService itemService;

    @Test
    void testSaveNewItem() throws Exception {
        Item item = Item.builder()
                .id(1L)
                .name("Дрель")
                .description("Инструмент")
                .available(true)
                .build();

        Mockito
                .when(itemService.saveItem(eq(1L), any(ItemDto.class)))
                .thenReturn(item);

        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Дрель",
                                  "description": "Инструмент",
                                  "available": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Дрель"));
    }

    @Test
    void testUpdateItem() throws Exception {
        Item item = Item.builder()
                .id(1L)
                .name("ПерфоДрель")
                .build();

        Mockito
                .when(itemService.updateItem(eq(1L), eq(1L), any(ItemUpdateDto.class)))
                .thenReturn(item);

        mockMvc.perform(patch("/items/1")
                        .header("X-Sharer-User-Id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "ПерфоДрель"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("ПерфоДрель"));
    }

    @Test
    void testSearchItems() throws Exception {
        ItemDto dto = ItemDto.builder()
                .id(1L)
                .name("Дрель")
                .build();

        Mockito
                .when(itemService.searchItems("дрель"))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/items/search")
                        .param("text", "дрель"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Дрель"));
    }

    @Test
    void testGetItemById() throws Exception {
        ItemDto dto = ItemDto.builder()
                .id(1L)
                .name("Дрель")
                .description("Инструмент")
                .available(true)
                .build();

        Mockito
                .when(itemService.findById(1L, 1L))
                .thenReturn(dto);

        mockMvc.perform(get("/items/1")
                        .header("X-Sharer-User-Id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Дрель"));
    }

    @Test
    void testGetItemsByOwnerId() throws Exception {
        ItemOwnerDto dto = new ItemOwnerDto(1L, "Дрель", "Инструмент", true,
                null, null, List.of());

        Mockito
                .when(itemService.findItemsByOwnerId(1L))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/items")
                        .header("X-Sharer-User-Id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Дрель"));
    }

    @Test
    void testAddComment() throws Exception {
        CommentDto dto = CommentDto.builder()
                .id(1L)
                .text("БестОфЗеБест")
                .authorName("Тимон")
                .created(LocalDateTime.now())
                .build();

        Mockito
                .when(itemService.addComment(eq(2L), eq(1L), any(CommentTextDto.class)))
                .thenReturn(dto);

        mockMvc.perform(post("/items/1/comment")
                        .header("X-Sharer-User-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "text": "БестОфЗеБест"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("БестОфЗеБест"))
                .andExpect(jsonPath("$.authorName").value("Тимон"));
    }
}
