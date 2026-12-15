package com.johngabb.springbootstudy.tickets;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;

@RepositoryRestResource(collectionResourceRel = "tickets", path = "tickets")
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByLastName(@Param("name") String name);

    Ticket findById(long id);
}
