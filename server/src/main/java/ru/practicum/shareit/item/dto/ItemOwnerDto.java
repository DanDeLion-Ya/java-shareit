package ru.practicum.shareit.item.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.practicum.shareit.booking.dto.BookingMiniDto;
import ru.practicum.shareit.comment.dto.CommentDto;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemOwnerDto {
    private Long id;

    private String name;

    private String description;

    private Boolean available;

    private BookingMiniDto lastBooking;

    private BookingMiniDto nextBooking;

    private List<CommentDto> comments;
}
