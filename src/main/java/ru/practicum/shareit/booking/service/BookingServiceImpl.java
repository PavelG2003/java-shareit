package ru.practicum.shareit.booking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.practicum.shareit.booking.dao.BookingRepository;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingMapper;
import ru.practicum.shareit.booking.dto.CreateBookingDto;
import ru.practicum.shareit.booking.enums.BookingState;
import ru.practicum.shareit.booking.enums.BookingStatus;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.exceptions.ForbiddenException;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.item.dao.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.dao.UserRepository;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    @Override
    public BookingDto bookingCreate(Long userId, CreateBookingDto create) {
        if (!create.getStart().isBefore(create.getEnd())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Начало бронирования должно быть раньше окончания"
            );
        }
        User user = findUser(userId);
        Item item = findItem(create.getItemId());
        if (!Boolean.TRUE.equals(item.getIsAvailable())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Вещь недоступна");
        }
        Booking booking = BookingMapper.toBooking(create, user, item);
        Booking created = bookingRepository.save(booking);
        return BookingMapper.toBookingDto(created);
    }

    @Override
    public BookingDto bookingConfirm(Long userId, Long bookingId, boolean approved) {
        Booking booking = findBooking(bookingId);

        if (!booking.getItem().getOwner().getId().equals(userId)) {
            throw new ForbiddenException(
                    "Только владелец вещи может изменить статус бронирования"
            );
        }

        booking.setStatus(approved ? BookingStatus.APPROVED : BookingStatus.REJECTED);
        return BookingMapper.toBookingDto(bookingRepository.save(booking));
    }

    @Override
    public BookingDto getBooking(Long userId, Long bookingId) {
        Booking booking = findBooking(bookingId);
        findUser(userId);
        Item item = booking.getItem();
        if (!item.getOwner().getId().equals(userId) && !booking.getBooker().getId().equals(userId)) {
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
        List<Booking> bookings = new ArrayList<>();
        try {
            bookingState = BookingState.valueOf(state.toUpperCase());
            switch (bookingState) {
                case ALL -> bookings = bookingRepository.findAllByBooker_IdOrderByStartDesc(userId);
                case PAST -> bookings = bookingRepository.findPastByBookerId(userId, LocalDateTime.now());
                case CURRENT -> bookings = bookingRepository.findCurrentByBookerId(userId, LocalDateTime.now());
                case FUTURE -> bookings = bookingRepository.findFutureByBookerId(userId, LocalDateTime.now());
                case WAITING -> bookings = bookingRepository.findAllByBooker_IdAndStatusOrderByStartDesc(userId, BookingStatus.WAITING);
                case REJECTED -> bookings = bookingRepository.findAllByBooker_IdAndStatusOrderByStartDesc(userId, BookingStatus.REJECTED);
            }
            return BookingMapper.toBookingDtoList(bookings);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Неизвестный state: " + state);
        }
    }

    @Override
    public List<BookingDto> getBookingForAllItems(Long userId, String state) {
        BookingState bookingState;
        List<Booking> bookings = new ArrayList<>();
        List<Item> userItems = findItemsByUserId(userId);
        if (userItems.isEmpty()) {
            throw new NotFoundException("У пользователя с id: " + userId + " нет вещей");
        }
        try {
            bookingState = BookingState.valueOf(state.toUpperCase());
            switch (bookingState) {
                case ALL -> bookings = bookingRepository.findAllByItemInOrderByStartDesc(userItems);
                case PAST -> bookings = bookingRepository.findPastByItem(userItems, LocalDateTime.now());
                case CURRENT -> bookings = bookingRepository.findCurrentByItem(userItems, LocalDateTime.now());
                case FUTURE -> bookings = bookingRepository.findFutureByItem(userItems, LocalDateTime.now());
                case WAITING -> bookings = bookingRepository.findAllByItemInAndStatusOrderByStartDesc(userItems, BookingStatus.WAITING);
                case REJECTED -> bookings = bookingRepository.findAllByItemInAndStatusOrderByStartDesc(userItems, BookingStatus.REJECTED);
            }
            return BookingMapper.toBookingDtoList(bookings);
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
                .orElseThrow(() -> new NotFoundException("Вещь с id: " + itemId + " не найдена"));
    }

    private List<Item> findItemsByUserId(Long userId) {
        return itemRepository.findAllByOwner_Id(userId);
    }
}
