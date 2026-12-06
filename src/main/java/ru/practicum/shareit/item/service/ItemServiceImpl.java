package ru.practicum.shareit.item.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.practicum.shareit.booking.dao.BookingRepository;
import ru.practicum.shareit.booking.enums.BookingStatus;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.exceptions.ForbiddenException;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.item.dao.CommentRepository;
import ru.practicum.shareit.item.dao.ItemRepository;
import ru.practicum.shareit.item.dto.CommentMapper;
import ru.practicum.shareit.item.dto.CreateCommentDto;
import ru.practicum.shareit.item.dto.ItemCreateDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemMapper;
import ru.practicum.shareit.item.dto.ItemResponseDto;
import ru.practicum.shareit.item.dto.ItemUpdateDto;
import ru.practicum.shareit.item.dto.ResponseCommentDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequestRepository;
import ru.practicum.shareit.user.dao.UserRepository;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final ItemRequestRepository itemRequestRepository;
    private final BookingRepository bookingRepository;
    private final CommentRepository commentRepository;

    @Override
    public ItemDto createItem(ItemCreateDto requestItem, Long userId) {
        User user = findUserById(userId);
        Item item = ItemMapper.toItemFromCreateDto(requestItem, user);
        if (requestItem.getRequestId() != null) {
            item.setRequest(itemRequestRepository.findById(requestItem.getRequestId())
                    .orElseThrow(() -> new NotFoundException(
                            "Запрос с id: " + requestItem.getRequestId() + " не найден"
                    )));
        }
        Item created = itemRepository.save(item);
        return ItemMapper.toItemDto(created);
    }

    @Override
    public ItemDto updateItem(Long userId, Long itemId, ItemUpdateDto requestItem) {
        findUserById(userId);
        Item item = findItemById(itemId);
        if (!item.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("Доступ на редактирование вещи запрещён");
        }
        Item updated = ItemMapper.updateItem(item, requestItem);
        itemRepository.save(updated);
        return ItemMapper.toItemDto(updated);
    }

    @Override
    public ItemResponseDto getItem(Long userId, Long itemId) {
        Item item = findItemById(itemId);
        LocalDateTime lastBookingDate = null;
        LocalDateTime nextBookingDate = null;
        if (item.getOwner().getId().equals(userId)) {
            LocalDateTime now = LocalDateTime.now();
            lastBookingDate = getLastBookingByItem(itemId, now);
            nextBookingDate = getNextBookingByItem(itemId, now);
        }
        List<Comment> comments = commentRepository.findAllByItem_id(itemId);
        List<ResponseCommentDto> responseComments = CommentMapper.responseCommentDtoList(comments);
        return ItemMapper.toItemResponseDto(item, responseComments, lastBookingDate, nextBookingDate);
    }

    @Override
    public List<ItemResponseDto> getAllUserItems(Long userId) {
        List<Item> userItems = itemRepository.findAllByOwner_Id(userId);
        return userItems.stream()
                .map(item -> {
                    LocalDateTime lastBookingDate = getLastBookingByItem(item.getId(), LocalDateTime.now());
                    LocalDateTime nextBookingDate = getNextBookingByItem(item.getId(), LocalDateTime.now());

                    List<Comment> comments = commentRepository.findAllByItem_id(item.getId());
                    List<ResponseCommentDto> responseComments = CommentMapper.responseCommentDtoList(comments);
                    return ItemMapper.toItemResponseDto(item, responseComments, lastBookingDate, nextBookingDate);
                })
                .toList();
    }

    @Override
    public List<ItemDto> searchItems(long userId, String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return itemRepository.searchAvailable(text).stream()
                .map(ItemMapper::toItemDto)
                .toList();
    }

    @Override
    public ResponseCommentDto createComment(Long userId, Long itemId, CreateCommentDto create) {
        Item item = findItemById(itemId);
        User author = findUserById(userId);
        LocalDateTime now = LocalDateTime.now();
        boolean hasRented = bookingRepository.existsByBooker_IdAndItem_IdAndStatusAndEndBefore(
                userId, itemId, BookingStatus.APPROVED, now
        );
        if (!hasRented) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Комментарий доступен после завершения подтверждённого бронирования"
            );
        }
        Comment comment = CommentMapper.fromCreateCommentDto(create, item, author);
        Comment saveComment = commentRepository.save(comment);
        return CommentMapper.toResponseDto(saveComment);
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id: " + userId + " не найден"));
    }

    private Item findItemById(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item с id: " + itemId + " не найден"));
    }

    private LocalDateTime getLastBookingByItem(Long itemId, LocalDateTime now) {
        return bookingRepository.findLastBookingByItem(itemId, now, PageRequest.of(0, 1)).stream()
                .findFirst()
                .map(Booking::getEnd)
                .orElse(null);
    }

    private LocalDateTime getNextBookingByItem(Long itemId, LocalDateTime now) {
        return bookingRepository.findNextBookingByItem(itemId, now, PageRequest.of(0, 1)).stream()
                .findFirst()
                .map(Booking::getStart)
                .orElse(null);
    }
}
