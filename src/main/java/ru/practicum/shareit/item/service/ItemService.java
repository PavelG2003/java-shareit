package ru.practicum.shareit.item.service;

import ru.practicum.shareit.item.dto.CreateCommentDto;
import ru.practicum.shareit.item.dto.ItemCreateDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemResponseDto;
import ru.practicum.shareit.item.dto.ItemUpdateDto;
import ru.practicum.shareit.item.dto.ResponseCommentDto;

import java.util.List;

public interface ItemService {

    ItemDto createItem(ItemCreateDto requestItem, Long userId);

    ItemDto updateItem(Long userId, Long itemId, ItemUpdateDto requestItem);

    ItemResponseDto getItem(Long userId, Long itemId);

    List<ItemResponseDto> getAllUserItems(Long userId);

    List<ItemDto> searchItems(long userId, String text);

    ResponseCommentDto createComment(Long userId, Long itemId, CreateCommentDto comment);
}
