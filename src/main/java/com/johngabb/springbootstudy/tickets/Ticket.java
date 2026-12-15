package com.johngabb.springbootstudy.tickets;

import com.johngabb.springbootstudy.meals.Meal;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String ticketNumber;
    private String lastName;

    @OneToMany(mappedBy = "meal", cascade = CascadeType.ALL)
    private List<Meal> meals = new ArrayList<>();

    private void initializeTicketNumber() {
        if (this.ticketNumber == null || this.ticketNumber.isEmpty()) {
            this.ticketNumber = String.valueOf(LocalDate.now().getYear()) + UUID.randomUUID().toString().substring(1,7);
        }
    }

    @Override
    public String toString() {
        return String.format("Ticket{id=%d, ticketNumber=%s, lastName=%s}", this.id, this.ticketNumber, this.lastName);
    }

    public Ticket() { initializeTicketNumber(); }

    public Ticket(String lastName) {
        this.lastName = lastName;
        initializeTicketNumber();
    }

    public String getLastName() {
        return this.lastName;
    }

    public String getTicketNumber() { return this.ticketNumber; }

    public long getId() { return this.id; }

    public void setLastName(String name) {
        this.lastName = ((name != null) || !name.isEmpty()) ? name : this.lastName; }
}
