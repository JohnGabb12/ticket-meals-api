package com.johngabb.springbootstudy.tickets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class LoadTickets {
    private static final Logger log = LoggerFactory.getLogger(LoadTickets.class);

    @Bean
    CommandLineRunner initTickets(TicketRepository repository) {
        return args -> {
//            log.info("Loading Ticket: {}", repository.save(new Ticket("Valencerina")));
//            log.info("Loading Ticket: {}", repository.save(new Ticket("Baday")));

        };
    }

}
