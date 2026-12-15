package com.johngabb.springbootstudy.tickets;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
public class TicketController {
    private final TicketRepository repository;
    private final TicketModelAssembler assembler;

    TicketController(TicketRepository repository, TicketModelAssembler assembler) {
        this.repository = repository;
        this.assembler = assembler;
    }

    @GetMapping("/tickets")
    CollectionModel<EntityModel<Ticket>> all() {
        List<EntityModel<Ticket>> tickets = repository.findAll().stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(tickets, linkTo(methodOn(TicketController.class).all()).withSelfRel());
    }

    @PostMapping("/tickets")
    ResponseEntity<?> newTicket(@RequestBody Ticket newTicket) {
        EntityModel<Ticket> entityModel = assembler.toModel(repository.save(newTicket));

        return ResponseEntity.created(entityModel.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(entityModel);
    }

    @GetMapping("/tickets/{id}")
    EntityModel<Ticket> one(@PathVariable Long id) {
        Ticket ticket = repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));

        // Creates "_links" with "self" and "tickets".
        return assembler.toModel(ticket);
    }

    @PutMapping("/tickets/{id}")
    ResponseEntity<?> replaceTicket(@RequestBody Ticket newTicket, @PathVariable Long id) {

        Ticket updatedTicket = repository.findById(id)
                .map(ticket -> {
                    ticket.setLastName(newTicket.getLastName());
                    return repository.save(ticket);
                }).orElseGet(() -> {
                    return repository.save(newTicket);
                });

        EntityModel<Ticket> entityModel = assembler.toModel(newTicket);

        return ResponseEntity
                .created(entityModel.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(entityModel);

    }

    @DeleteMapping("/tickets/{id}")
    ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
        repository.deleteById(id);

        return ResponseEntity.noContent().build();
    }


}
