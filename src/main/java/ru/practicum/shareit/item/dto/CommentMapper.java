package ru.practicum.shareit.item.dto;

import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CommentMapper {

    public static Comment fromCreateCommentDto(CreateCommentDto create, Item item, User author) {
        Comment comment = new Comment();
        comment.setText(create.getText());
        comment.setItem(item);
        comment.setAuthor(author);
        comment.setCreated(LocalDateTime.now());
        return comment;
    }

    public static ResponseCommentDto toResponseDto(Comment comment) {
        ResponseCommentDto response = new ResponseCommentDto();
        response.setId(comment.getId());
        response.setCreated(comment.getCreated());
        response.setAuthorName(comment.getAuthor().getName());
        response.setText(comment.getText());
        return response;
    }

    public static List<ResponseCommentDto> responseCommentDtoList(List<Comment> comments) {
        List<ResponseCommentDto> dtos = new ArrayList<>();
        for (Comment comment : comments) {
            ResponseCommentDto dto = CommentMapper.toResponseDto(comment);
            dtos.add(dto);
        }
        return dtos;
    }
}
