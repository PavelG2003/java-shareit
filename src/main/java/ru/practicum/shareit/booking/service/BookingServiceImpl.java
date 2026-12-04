package ru.practicum.shareit.booking.service;

import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.dao.BookingRepository;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingMapper;
import ru.practicum.shareit.booking.dto.CreateBookingDto;
import ru.practicum.shareit.booking.enums.BookingStatus;
import ru.practicum.shareit.booking.enums.BookingState;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.exceptions.ForbiddenException;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.item.dao.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.dao.UserRepository;
import ru.practicum.shareit.user.model.User;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    @Override
    public BookingDto bookingCreate(Long userId, CreateBookingDto create) {
        User user = findUser(userId);
        Item item = findItem(create.getItemId());
        Booking booking = BookingMapper.toBooking(create, user, item);
        Booking created =  bookingRepository.save(booking);
        return BookingMapper.toBookingDto(created);
    }

    @Override
    public BookingDto bookingConfirm(Long userId, Long bookingId, boolean approved) {
        User user = findUser(userId);
        Booking booking = findBooking(bookingId);
        Item item = booking.getItem();
        if (!Objects.equals(item.getOwner(), user)) {
            throw new ForbiddenException(
                    "Пользователь с id: " + userId + " не является владельцем вещи с id: " + item.getId()
            );
        }
        if (approved) {
            booking.setStatus(BookingStatus.APPROVED);
        } else {
            booking.setStatus(BookingStatus.REJECTED);
        }
        return BookingMapper.toBookingDto(booking);
    }

    @Override
    public BookingDto getBooking(Long userId, Long bookingId) {
        Booking booking = findBooking(bookingId);
        User user = findUser(userId);
        Item item = findItem(booking.getItem().getId());
        if (!Objects.equals(item.getOwner(), user) && !Objects.equals(booking.getBooker(), user)) {
            throw new ForbiddenException(
                    "Пользователь с id: " + userId + " не является владельцем вещи с id: " + item.getId() +
                    " и также пользователь с id: " + userId + " не является букером! Выдача букинга запрещена!"
            );
        }
        return BookingMapper.toBookingDto(booking);
    }

    @Override
    public List<BookingDto> getBookingList(Long userId, String state) {
        BookingState bookingState;
        List<Booking> bookings;
        try {
            bookingState = BookingState.valueOf(state.toUpperCase());
            switch (bookingState) {
                case ALL -> bookings = bookingRepository.findAllByBooker_IdOrderByStartDesc(userId);
                case PAST -> bookings = bookingRepository.findPastByBookerId(userId, )
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Неизвестный state: " + state);
        }
    }

    private Booking findBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Букинг с id: " + bookingId + " не найден"));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id: " + userId + " не найден"));
    }

    private Item findItem(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id: " + itemId + " не найден"));
    }
}
