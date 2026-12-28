package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.dto.UserUpdateDto;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserClient userClient;

    @Test
    void testGetUserById() throws Exception {

        UserDto dto = new UserDto(1L, "Яша", "yasha@mail.ru");

        Mockito
                .when(userClient.getUserById(1L))
                .thenReturn(ResponseEntity.ok(dto));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Яша"))
                .andExpect(jsonPath("$.email").value("yasha@mail.ru"));
    }

    @Test
    void testGetAllUsers() throws Exception {
        Mockito
                .when(userClient.getAllUsers())
                .thenReturn(ResponseEntity.ok("[]"));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk());
    }

    @Test
    void testSaveNewUser() throws Exception {
        UserDto dto = new UserDto(1L, "Яша", "yasha@mail.ru");

        Mockito
                .when(userClient.saveNewUser(any(UserDto.class)))
                .thenReturn(ResponseEntity.ok(dto));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Яша",
                                  "email": "yasha@mail.ru"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Яша"))
                .andExpect(jsonPath("$.email").value("yasha@mail.ru"));
    }

    @Test
    void testSaveNewUserInvalidEmail() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Яша",
                                  "email": "noEmail"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateUser() throws Exception {
        UserDto dto = new UserDto(1L, "BigЯша", "big@mail.ru");

        Mockito
                .when(userClient.updateUser(eq(1L), any(UserUpdateDto.class)))
                .thenReturn(ResponseEntity.ok(dto));

        mockMvc.perform(patch("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "BigЯша",
                                  "email": "big@mail.ru"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("BigЯша"));
    }

    @Test
    void testDeleteUser() throws Exception {
        Mockito
                .when(userClient.deleteUser(1L))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isOk());

        Mockito.verify(userClient).deleteUser(1L);
    }
}
