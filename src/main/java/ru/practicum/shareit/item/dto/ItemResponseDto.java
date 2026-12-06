package ru.practicum.shareit.item.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItemResponseDto {
    Long id;
    String name;
    String description;
    LocalDateTime lastBooking;
    LocalDateTime nextBooking;
    boolean available;
    List<ResponseCommentDto> comments;
}
