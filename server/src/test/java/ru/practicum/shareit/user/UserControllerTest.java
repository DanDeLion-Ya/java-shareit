package ru.practicum.shareit.user;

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
import ru.practicum.shareit.user.dto.UserUpdateDto;
import ru.practicum.shareit.user.model.User;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc
@Import(UserMapper.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void testGetUserById() throws Exception {
        User user = User.builder()
                .id(1L)
                .name("Яша")
                .email("yasha@mail.ru")
                .build();

        Mockito
                .when(userService.findById(1L))
                .thenReturn(user);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Яша"))
                .andExpect(jsonPath("$.email").value("yasha@mail.ru"));
    }

    @Test
    void testGetAllUsers() throws Exception {
        User user1 = User.builder()
                .id(1L)
                .name("Яша")
                .email("yasha@mail.ru")
                .build();

        User user2 = User.builder()
                .id(2L)
                .name("Тимон")
                .email("timon@mail.ru")
                .build();

        List<User> users = List.of(user1, user2);

        Mockito
                .when(userService.findAllUsers())
                .thenReturn(users);


        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Яша"));
    }

    @Test
    void testSaveNewUser() throws Exception {
        User user = User.builder()
                .id(1L)
                .name("Яша")
                .email("yasha@mail.ru")
                .build();

        Mockito
                .when(userService.saveUser(any(User.class)))
                .thenReturn(user);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Яша",
                                  "email": "yasha@mail.ru"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Яша"));
    }

    @Test
    void testUpdateUser() throws Exception {
        User user = User.builder()
                .id(1L)
                .name("BigЯша")
                .email("bigyasha@mail.ru")
                .build();

        Mockito
                .when(userService.updateUser(eq(1L), any(UserUpdateDto.class)))
                .thenReturn(user);

        mockMvc.perform(patch("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "BigЯша",
                                  "email": "bigyasha@mail.ru"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("BigЯша"))
                .andExpect(jsonPath("$.email").value("bigyasha@mail.ru"));
    }

    @Test
    void testDeleteUser() throws Exception {
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isOk());

        Mockito.verify(userService).deleteUser(1L);
    }
}