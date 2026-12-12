package com.resolveit.resolveitapp.serviceImpl;

import com.resolveit.resolveitapp.dto.*;
import com.resolveit.resolveitapp.enm.Role;
import com.resolveit.resolveitapp.enm.TicketStatus;
import com.resolveit.resolveitapp.entity.Ticket;
import com.resolveit.resolveitapp.entity.User;
import com.resolveit.resolveitapp.exception.InvalidCredentialsException;
import com.resolveit.resolveitapp.exception.TicketNotFoundException;
import com.resolveit.resolveitapp.mapper.TicketMapper;
import com.resolveit.resolveitapp.repository.TicketRepository;
import com.resolveit.resolveitapp.repository.UserRepository;
import com.resolveit.resolveitapp.service.TicketService;
import com.resolveit.resolveitapp.util.SensitiveDataMasker;
import com.resolveit.resolveitapp.util.SensitiveDataMasker.Masked;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketMapper ticketMapper;

    public TicketServiceImpl(TicketRepository ticketRepository,
                             UserRepository userRepository,
                             TicketMapper ticketMapper) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.ticketMapper = ticketMapper;
    }

    private String currentEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // ======================= EMPLOYEE =======================

    @Override
    @Transactional
    public TicketResponse createTicket(TicketRequest request) {

        User user = userRepository.findByEmail(currentEmail())
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        Ticket ticket = ticketMapper.toEntity(request);
        ticket.setStatus(TicketStatus.OPEN);   // controlled by the server
        ticket.setCreatedBy(user);
        ticket.setAssignedTo(null);

        Masked t = SensitiveDataMasker.mask(request.getTitle());
        Masked d = SensitiveDataMasker.mask(request.getDescription());
        ticket.setTitle(t.text());
        ticket.setDescription(d.text());

        TicketResponse response = ticketMapper.toDto(ticketRepository.save(ticket));
        response.setWarning(SensitiveDataMasker.warning(t, d));
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketResponse> getMyTickets() {
        return ticketRepository.findByCreatedByEmail(currentEmail())
                .stream().map(ticketMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TicketResponse getTicketById(Long ticketId) {
        Ticket ticket = ticketRepository.findByIdAndCreatedByEmail(ticketId, currentEmail())
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found"));
        return ticketMapper.toDto(ticket);
    }

    @Override
    @Transactional
    public TicketResponse updateTicket(Long ticketId, TicketUpdateRequest request) {

        Ticket ticket = ticketRepository.findByIdAndCreatedByEmail(ticketId, currentEmail())
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found"));

        if (ticket.getStatus() != TicketStatus.OPEN) {
            throw new IllegalStateException("Only open tickets can be edited");
        }

        Masked t = SensitiveDataMasker.mask(request.getTitle());
        Masked d = SensitiveDataMasker.mask(request.getDescription());
        ticket.setTitle(t.text());
        ticket.setDescription(d.text());

        TicketResponse response = ticketMapper.toDto(ticketRepository.save(ticket));
        response.setWarning(SensitiveDataMasker.warning(t, d));
        return response;
    }

    // ======================= AGENT =======================

    @Override
    @Transactional(readOnly = true)
    public List<TicketResponse> getAssignedTickets() {
        return ticketRepository.findByAssignedToEmail(currentEmail())
                .stream().map(ticketMapper::toDto).toList();
    }

    @Override
    @Transactional
    public TicketResponse updateTicketStatus(Long ticketId, TicketStatusUpdateRequest request) {

        // only the agent the ticket is assigned to can change its status
        Ticket ticket = ticketRepository.findByIdAndAssignedToEmail(ticketId, currentEmail())
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found"));

        ticket.setStatus(request.getStatus());

        return ticketMapper.toDto(ticketRepository.save(ticket));
    }

    // ======================= ADMIN =======================

    @Override
    @Transactional(readOnly = true)
    public Page<TicketResponse> getAllTickets(Pageable pageable) {
        return ticketRepository.findAll(pageable).map(ticketMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketResponse> getTicketsByStatus(TicketStatus status) {
        return ticketRepository.findByStatus(status)
                .stream().map(ticketMapper::toDto).toList();
    }

    @Override
    @Transactional
    public TicketResponse assignTicket(Long ticketId, AssignTicketRequest request) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found"));

        User agent = userRepository.findById(request.getAgentId())
                .orElseThrow(() -> new TicketNotFoundException("Agent not found"));

        if (agent.getRole() != Role.AGENT) {
            throw new IllegalArgumentException("Selected user is not an agent");
        }
        if (!agent.isEnabled()) {
            throw new IllegalArgumentException("Selected agent is disabled");
        }

        ticket.setAssignedTo(agent);

        return ticketMapper.toDto(ticketRepository.save(ticket));
    }
}
