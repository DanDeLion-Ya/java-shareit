package ru.practicum.shareit.booking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class BookingCreateDto {
    private Long itemId;

    private LocalDateTime start;

    private LocalDateTime end;
}