package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.dto.BookingCreateDto;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
@AutoConfigureMockMvc
public class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingClient bookingClient;

    @Test
    void testCreateBooking() throws Exception {
        Map<String, Object> response = Map.of(
                "id", 1,
                "status", "WAITING"
        );

        Mockito
                .when(bookingClient.createBooking(eq(2L), any(BookingCreateDto.class)))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(post("/bookings")
                        .header("X-Sharer-User-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "itemId": 1,
                              "start": "2030-01-01T10:00:00",
                              "end": "2030-01-03T10:00:00"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("WAITING"));
    }

    @Test
    void testCreateBookingInvalid() throws Exception {
        mockMvc.perform(post("/bookings")
                        .header("X-Sharer-User-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemId": null,
                                  "start": null,
                                  "end": null
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testApproveBooking() throws Exception {
        Map<String, Object> response = Map.of(
                "id", 1,
                "status", "APPROVED"
        );

        Mockito
                .when(bookingClient.approveBooking(1L, 1L, true))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(patch("/bookings/1")
                        .header("X-Sharer-User-Id", "1")
                        .param("approved", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void testGetBookingById() throws Exception {
        Map<String, Object> response = Map.of(
                "id", 1
        );

        Mockito
                .when(bookingClient.getBookingById(2L, 1L))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/bookings/1")
                        .header("X-Sharer-User-Id", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testGetAllBookingsByUser() throws Exception {
        Mockito
                .when(bookingClient.getAllBookingsByUser(2L, State.ALL))
                .thenReturn(ResponseEntity.ok("[]"));

        mockMvc.perform(get("/bookings")
                        .header("X-Sharer-User-Id", "2"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAllBookingsByOwner() throws Exception {
        Mockito
                .when(bookingClient.getAllBookingsByOwner(1L, State.ALL))
                .thenReturn(ResponseEntity.ok("[]"));

        mockMvc.perform(get("/bookings/owner")
                        .header("X-Sharer-User-Id", "1"))
                .andExpect(status().isOk());
    }
}
