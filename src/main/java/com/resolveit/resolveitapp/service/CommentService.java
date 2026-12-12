package com.resolveit.resolveitapp.service;

import com.resolveit.resolveitapp.dto.CommentRequest;
import com.resolveit.resolveitapp.dto.CommentResponse;

import java.util.List;

public interface CommentService {

    List<CommentResponse> getComments(Long ticketId);

    CommentResponse addComment(Long ticketId, CommentRequest request);
}
