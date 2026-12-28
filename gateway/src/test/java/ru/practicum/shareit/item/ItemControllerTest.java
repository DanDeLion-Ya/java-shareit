package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.comment.dto.CommentTextDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemUpdateDto;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
@AutoConfigureMockMvc
public class ItemControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ItemClient itemClient;

    @Test
    void testSaveNewItem() throws Exception {
        ItemDto itemDto = new ItemDto();
        itemDto.setId(1L);
        itemDto.setName("Дрель");
        itemDto.setDescription("Инструмент");
        itemDto.setAvailable(true);

        Mockito
                .when(itemClient.saveNewItem(eq(1L), any(ItemDto.class)))
                .thenReturn(ResponseEntity.ok(itemDto));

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
    void testSaveNewItemInvalid() throws Exception {
        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "description": "Инструмент",
                                  "available": true
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateItem() throws Exception {
        ItemDto dto = new ItemDto();
        dto.setId(1L);
        dto.setName("ПерфоДрель");

        Mockito
                .when(itemClient.updateItem(eq(1L), eq(1L), any(ItemUpdateDto.class)))
                .thenReturn(ResponseEntity.ok(dto));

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
        Mockito
                .when(itemClient.searchItems("дрель"))
                .thenReturn(ResponseEntity.ok("[]"));

        mockMvc.perform(get("/items/search")
                        .param("text", "дрель"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetItemById() throws Exception {
        ItemDto dto = new ItemDto();
        dto.setId(1L);
        dto.setName("Дрель");
        dto.setDescription("Инструмент");
        dto.setAvailable(true);

        Mockito
                .when(itemClient.getItemById(1L, 1L))
                .thenReturn(ResponseEntity.ok(dto));

        mockMvc.perform(get("/items/1")
                        .header("X-Sharer-User-Id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Дрель"));
    }

    @Test
    void testGetItemsByOwnerId() throws Exception {
        Mockito
                .when(itemClient.getItemsByOwnerId(1L))
                .thenReturn(ResponseEntity.ok("[]"));

        mockMvc.perform(get("/items")
                        .header("X-Sharer-User-Id", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void testAddComment() throws Exception {
        Mockito
                .when(itemClient.addComment(eq(2L), eq(1L), any(CommentTextDto.class)))
                .thenReturn(ResponseEntity.ok("{}"));

        mockMvc.perform(post("/items/1/comment")
                        .header("X-Sharer-User-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "text": "<БестОфЗеБест>"
                                }
                                """))
                .andExpect(status().isOk());

        Mockito.verify(itemClient).addComment(eq(2L), eq(1L), any(CommentTextDto.class));
    }

    @Test
    void testAddCommentBlankText() throws Exception {
        mockMvc.perform(post("/items/1/comment")
                        .header("X-Sharer-User-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "text": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}