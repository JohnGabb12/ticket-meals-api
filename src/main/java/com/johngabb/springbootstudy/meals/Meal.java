package com.johngabb.springbootstudy.meals;

import com.johngabb.springbootstudy.tickets.Ticket;
import jakarta.persistence.*;

@Entity
public class Meal {

    private @Id @GeneratedValue(strategy = GenerationType.AUTO) long id;

    private MealType mealType;
    private String specialInstruction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    public Meal() {}

    public Meal(Ticket ticket, MealType mealType, String specialInstruction) {
        this.ticket = ticket;
        this.mealType = mealType;
        if (specialInstruction != null) {
            this.specialInstruction = specialInstruction.isEmpty() ? "" : specialInstruction;
        } else {
            this.specialInstruction = "";
        }
    }

    public MealType getMealType() {
        return mealType;
    }

    public void setMealType(MealType mealType) {
        this.mealType = mealType;
    }

    public String getSpecialInstruction() {
        return specialInstruction;
    }

    public void setSpecialInstruction(String specialInstruction) {
        this.specialInstruction = specialInstruction == null ? this.specialInstruction : specialInstruction;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public long getId() {
        return id;
    }
}
