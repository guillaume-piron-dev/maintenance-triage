package fr.untelec.triage.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByStatusOrderByIdDesc(Status status);

    List<Ticket> findAllByOrderByIdDesc();
}
