package com.resolveit.resolveitapp.serviceImpl;

import com.resolveit.resolveitapp.dto.CommentRequest;
import com.resolveit.resolveitapp.dto.CommentResponse;
import com.resolveit.resolveitapp.enm.Role;
import com.resolveit.resolveitapp.enm.TicketStatus;
import com.resolveit.resolveitapp.entity.Comment;
import com.resolveit.resolveitapp.entity.Ticket;
import com.resolveit.resolveitapp.entity.User;
import com.resolveit.resolveitapp.exception.InvalidCredentialsException;
import com.resolveit.resolveitapp.exception.TicketNotFoundException;
import com.resolveit.resolveitapp.mapper.CommentMapper;
import com.resolveit.resolveitapp.repository.CommentRepository;
import com.resolveit.resolveitapp.repository.TicketRepository;
import com.resolveit.resolveitapp.repository.UserRepository;
import com.resolveit.resolveitapp.service.CommentService;
import com.resolveit.resolveitapp.util.SensitiveDataMasker;
import com.resolveit.resolveitapp.util.SensitiveDataMasker.Masked;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    public CommentServiceImpl(CommentRepository commentRepository,
                              TicketRepository ticketRepository,
                              UserRepository userRepository,
                              CommentMapper commentMapper) {
        this.commentRepository = commentRepository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.commentMapper = commentMapper;
    }

    private User currentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));
    }

    // Only the ticket's creator, its assigned agent, or an admin may see or write comments.
    // Everyone else gets 404 so the ticket's existence is not revealed.
    private Ticket accessibleTicket(Long ticketId, User me) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found"));

        boolean allowed = me.getRole() == Role.ADMIN
                || ticket.getCreatedBy().getId().equals(me.getId())
                || (ticket.getAssignedTo() != null && ticket.getAssignedTo().getId().equals(me.getId()));

        if (!allowed) {
            throw new TicketNotFoundException("Ticket not found");
        }
        return ticket;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getComments(Long ticketId) {
        accessibleTicket(ticketId, currentUser());
        return commentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream().map(commentMapper::toDto).toList();
    }

    @Override
    @Transactional
    public CommentResponse addComment(Long ticketId, CommentRequest request) {
        User me = currentUser();
        Ticket ticket = accessibleTicket(ticketId, me);

        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new IllegalStateException("Closed tickets cannot receive new comments");
        }

        Comment comment = new Comment();
        comment.setTicket(ticket);
        comment.setAuthor(me);
        Masked m = SensitiveDataMasker.mask(request.getMessage().trim());
        comment.setMessage(m.text());

        CommentResponse response = commentMapper.toDto(commentRepository.save(comment));
        response.setWarning(SensitiveDataMasker.warning(m));
        return response;
    }
}
