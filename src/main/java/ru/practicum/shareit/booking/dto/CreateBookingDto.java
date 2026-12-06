package ru.practicum.shareit.booking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateBookingDto {

    @Future
    @NotNull
    LocalDateTime start;

    @Future
    @NotNull
    LocalDateTime end;

    @NotNull
    Long itemId;
}
