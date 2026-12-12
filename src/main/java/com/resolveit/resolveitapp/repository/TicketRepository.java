package com.resolveit.resolveitapp.repository;

import com.resolveit.resolveitapp.enm.TicketStatus;
import com.resolveit.resolveitapp.entity.Ticket;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByCreatedByEmail(String email);

    Optional<Ticket> findByIdAndCreatedByEmail(Long id, String email);

    List<Ticket> findByAssignedToEmail(String email);

    Optional<Ticket> findByIdAndAssignedToEmail(Long id, String email);

    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket> findByCreatedAtAfter(LocalDateTime from);

    List<Ticket> findByUpdatedAtAfter(LocalDateTime from);

    // loads createdBy / assignedTo in the same query (avoids N+1)
    @EntityGraph(attributePaths = {"createdBy", "assignedTo", "incident"})
    Page<Ticket> findAll(Pageable pageable);
}
