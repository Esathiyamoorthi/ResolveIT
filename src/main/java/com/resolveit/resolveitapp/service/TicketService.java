package com.resolveit.resolveitapp.service;

import com.resolveit.resolveitapp.dto.*;
import com.resolveit.resolveitapp.enm.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TicketService {

    // employee
    TicketResponse createTicket(TicketRequest request);
    List<TicketResponse> getMyTickets();
    TicketResponse getTicketById(Long ticketId);
    TicketResponse updateTicket(Long ticketId, TicketUpdateRequest request);

    // agent
    List<TicketResponse> getAssignedTickets();
    TicketResponse updateTicketStatus(Long ticketId, TicketStatusUpdateRequest request);

    // admin
    Page<TicketResponse> getAllTickets(Pageable pageable);
    List<TicketResponse> getTicketsByStatus(TicketStatus status);
    TicketResponse assignTicket(Long ticketId, AssignTicketRequest request);
}
