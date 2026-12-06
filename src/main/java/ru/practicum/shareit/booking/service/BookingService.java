package ru.practicum.shareit.booking.service;

import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.CreateBookingDto;

import java.util.List;

public interface BookingService {

    BookingDto bookingCreate(Long userId, CreateBookingDto create);

    BookingDto bookingConfirm(Long userId, Long bookingId, boolean approved);

    BookingDto getBooking(Long userId, Long bookingId);

    List<BookingDto> getBookingList(Long userId, String state);

    List<BookingDto> getBookingForAllItems(Long userId, String state);
}
