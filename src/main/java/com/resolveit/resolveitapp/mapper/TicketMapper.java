package com.resolveit.resolveitapp.mapper;

import com.resolveit.resolveitapp.dto.TicketRequest;
import com.resolveit.resolveitapp.dto.TicketResponse;
import com.resolveit.resolveitapp.entity.Ticket;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {

    // dto -> entity (status, createdBy and assignedTo are set by the service)
    public Ticket toEntity(TicketRequest dto) {
        Ticket ticket = new Ticket();
        ticket.setTitle(dto.getTitle());
        ticket.setDescription(dto.getDescription());
        ticket.setPriority(dto.getPriority());
        return ticket;
    }

    // entity -> dto
    public TicketResponse toDto(Ticket ticket) {
        TicketResponse response = new TicketResponse();
        response.setId(ticket.getId());
        response.setTitle(ticket.getTitle());
        response.setDescription(ticket.getDescription());
        response.setStatus(ticket.getStatus());
        response.setPriority(ticket.getPriority());
        response.setCreatedAt(ticket.getCreatedAt());
        response.setUpdatedAt(ticket.getUpdatedAt());
        response.setCreatedByEmail(ticket.getCreatedBy().getEmail());
        if (ticket.getAssignedTo() != null) {
            response.setAssignedToEmail(ticket.getAssignedTo().getEmail());
        }
        if (ticket.getIncident() != null) {
            response.setIncidentTitle(ticket.getIncident().getTitle());
        }
        return response;
    }
}
