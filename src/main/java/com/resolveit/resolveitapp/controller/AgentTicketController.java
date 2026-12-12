package com.resolveit.resolveitapp.controller;

import com.resolveit.resolveitapp.dto.TicketResponse;
import com.resolveit.resolveitapp.dto.TicketStatusUpdateRequest;
import com.resolveit.resolveitapp.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Agent endpoints: /resolveit/agent/tickets */
@RestController
@RequestMapping("/resolveit/agent/tickets")
public class AgentTicketController {

    private final TicketService ticketService;

    public AgentTicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public List<TicketResponse> getAssignedTickets() {
        return ticketService.getAssignedTickets();
    }

    @PatchMapping("/{id}/status")
    public TicketResponse updateStatus(@PathVariable Long id,
                                       @Valid @RequestBody TicketStatusUpdateRequest request) {
        return ticketService.updateTicketStatus(id, request);
    }
}
