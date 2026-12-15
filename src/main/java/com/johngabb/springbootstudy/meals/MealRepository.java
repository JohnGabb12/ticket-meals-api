package com.johngabb.springbootstudy.meals;

import com.johngabb.springbootstudy.tickets.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;

@RepositoryRestResource(collectionResourceRel = "meals", path = "meals")
public interface MealRepository extends JpaRepository<Meal, Long> {

    List<Meal> findByTicketId(Long ticketId);

    List<Meal> findByTicket_Id(Long ticketId); // alternative explicit

    List<Meal> findByTicket(Ticket Ticket);    // for objects themselves

    List<Meal> findByMealType(MealType mealType);

    Meal findById(long id);
}
