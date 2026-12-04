package ru.practicum.shareit.booking.dto;

import lombok.Data;
import org.springframework.cglib.core.Local;
import ru.practicum.shareit.booking.enums.BookingStatus;
import ru.practicum.shareit.item.dto.ItemShortDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.model.User;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * TODO Sprint add-bookings.
 */
@Data
public class BookingDto {
    Long id;
    LocalDateTime start;
    LocalDateTime end;
    ItemShortDto item;
    Long userId;
    BookingStatus status;
}
