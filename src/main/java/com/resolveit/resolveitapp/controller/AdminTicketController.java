package com.resolveit.resolveitapp.controller;

import com.resolveit.resolveitapp.dto.AssignTicketRequest;
import com.resolveit.resolveitapp.dto.TicketResponse;
import com.resolveit.resolveitapp.enm.TicketStatus;
import com.resolveit.resolveitapp.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin endpoints: /resolveit/admin/tickets */
@RestController
@RequestMapping("/resolveit/admin/tickets")
public class AdminTicketController {

    private final TicketService ticketService;

    public AdminTicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public Page<TicketResponse> getAllTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        size = Math.max(1, Math.min(size, 50));   // cap page size
        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        return ticketService.getAllTickets(PageRequest.of(Math.max(page, 0), size, sort));
    }

    @GetMapping("/filter")
    public List<TicketResponse> filterByStatus(@RequestParam TicketStatus status) {
        return ticketService.getTicketsByStatus(status);
    }

    @PatchMapping("/{id}/assign")
    public TicketResponse assignTicket(@PathVariable Long id,
                                       @Valid @RequestBody AssignTicketRequest request) {
        return ticketService.assignTicket(id, request);
    }
}
