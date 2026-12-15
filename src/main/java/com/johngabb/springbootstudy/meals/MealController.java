package com.johngabb.springbootstudy.meals;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.swing.text.html.parser.Entity;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
public class MealController {
    private final MealRepository repository;
    private final MealModelAssembler assembler;

    MealController(MealRepository repository, MealModelAssembler assembler) {
        this.repository = repository;
        this.assembler = assembler;
    }

    @GetMapping("/meals")
    public CollectionModel<EntityModel<Meal>> all(
            @RequestParam(required = false) Long ticketId,
            @RequestParam(required = false) MealType mealType) {

        List<Meal> meals;
        if (ticketId != null) {
            meals = repository.findByTicketId(ticketId);
        } else if (mealType != null) {
            meals = repository.findByMealType(mealType);
        } else {
            meals = repository.findAll();
        }

        List<EntityModel<Meal>> models = meals.stream()
                .map(assembler::toModel)
                .toList();

        return CollectionModel.of(
                models,
                linkTo(methodOn(MealController.class).all(ticketId, mealType)).withSelfRel()
        );
    }

    @GetMapping("/meals/{id}")
    public EntityModel<Meal> one(@PathVariable long id) {
        Meal meal = repository.findById(id);
        if (meal == null) {
            throw new MealNotFoundException(id);
        }

        return assembler.toModel(meal);
    };

    @PostMapping("/meals")
    ResponseEntity<?> newMeal(@RequestBody Meal newMeal) {
        EntityModel<Meal> entityModel = assembler.toModel(repository.save(newMeal));
        return ResponseEntity.created(entityModel.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(entityModel);
    }

}
