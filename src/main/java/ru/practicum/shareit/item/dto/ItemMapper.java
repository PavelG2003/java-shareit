package ru.practicum.shareit.item.dto;

import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.List;

public class ItemMapper {
    public static ItemDto toItemDto(Item item) {
        return new ItemDto(
                item.getId(),
                item.getOwner().getId(),
                item.getName(),
                item.getDescription(),
                item.getIsAvailable(),
                item.getRequest() != null ? item.getRequest().getId() : null
        );
    }

    public static ItemShortDto toItemShortDto(Item item) {
        return new ItemShortDto(
                item.getId(),
                item.getName(),
                item.getDescription()
        );
    }

    public static ItemResponseDto toItemResponseDto(
            Item item,
            List<ResponseCommentDto> commentsList,
            LocalDateTime lastBookingDate,
            LocalDateTime nextBookingDate
    ) {
        return new ItemResponseDto(
                item.getId(),
                item.getName(),
                item.getDescription(),
                lastBookingDate,
                nextBookingDate,
                item.getIsAvailable(),
                commentsList
        );
    }

    public static Item updateItem(Item item, ItemUpdateDto updateItem) {
        if (updateItem.getDescription() != null) {
            item.setDescription(updateItem.getDescription());
        }
        if (updateItem.getName() != null) {
            item.setName(updateItem.getName());
        }
        if (updateItem.getAvailable() != null) {
            item.setIsAvailable(updateItem.getAvailable());
        }
        return item;
    }

    public static Item toItemFromCreateDto(ItemCreateDto requestItem, User user) {
        Item item = new Item();
        item.setOwner(user);
        item.setName(requestItem.getName());
        item.setDescription(requestItem.getDescription());
        item.setIsAvailable(requestItem.getAvailable());
        return  item;
    }
}
