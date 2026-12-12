package com.resolveit.resolveitapp.controller;

import com.resolveit.resolveitapp.dto.CommentRequest;
import com.resolveit.resolveitapp.dto.CommentResponse;
import com.resolveit.resolveitapp.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Any signed-in role; the service checks the user may access the ticket. */
@RestController
@RequestMapping("/resolveit/tickets/{ticketId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public List<CommentResponse> getComments(@PathVariable Long ticketId) {
        return commentService.getComments(ticketId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse addComment(@PathVariable Long ticketId,
                                      @Valid @RequestBody CommentRequest request) {
        return commentService.addComment(ticketId, request);
    }
}
