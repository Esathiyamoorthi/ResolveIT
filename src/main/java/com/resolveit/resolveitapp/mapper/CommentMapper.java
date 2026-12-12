package com.resolveit.resolveitapp.mapper;

import com.resolveit.resolveitapp.dto.CommentResponse;
import com.resolveit.resolveitapp.entity.Comment;
import org.springframework.stereotype.Component;

@Component
public class CommentMapper {

    public CommentResponse toDto(Comment c) {
        CommentResponse r = new CommentResponse();
        r.setId(c.getId());
        r.setTicketId(c.getTicket().getId());
        r.setAuthorEmail(c.getAuthor().getEmail());
        r.setAuthorName(c.getAuthor().getFullName());
        r.setAuthorRole(c.getAuthor().getRole());
        r.setMessage(c.getMessage());
        r.setCreatedAt(c.getCreatedAt());
        return r;
    }
}
