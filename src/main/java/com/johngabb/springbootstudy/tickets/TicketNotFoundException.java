package com.johngabb.springbootstudy.tickets;

public class TicketNotFoundException extends RuntimeException{

    TicketNotFoundException(Long id) {
        super("Could not find ticket " + String.valueOf(id));
    }
}
