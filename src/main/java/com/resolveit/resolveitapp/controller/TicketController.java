package com.resolveit.resolveitapp.controller;

import com.resolveit.resolveitapp.dto.*;
import com.resolveit.resolveitapp.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Employee endpoints: /resolveit/employee/tickets */
@RestController
@RequestMapping("/resolveit/employee/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse createTicket(@Valid @RequestBody TicketRequest request) {
        return ticketService.createTicket(request);
    }

    @GetMapping
    public List<TicketResponse> getMyTickets() {
        return ticketService.getMyTickets();
    }

    @GetMapping("/{id}")
    public TicketResponse getTicketById(@PathVariable Long id) {
        return ticketService.getTicketById(id);
    }

    @PutMapping("/{id}")
    public TicketResponse updateTicket(@PathVariable Long id,
                                       @Valid @RequestBody TicketUpdateRequest request) {
        return ticketService.updateTicket(id, request);
    }
}
