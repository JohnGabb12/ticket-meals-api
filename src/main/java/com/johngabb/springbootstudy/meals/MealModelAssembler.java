package com.johngabb.springbootstudy.meals;


import org.jspecify.annotations.NullMarked;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class MealModelAssembler implements RepresentationModelAssembler<Meal, EntityModel<Meal>> {

    @Override
    @NullMarked
    public EntityModel<Meal> toModel(Meal meal) {
        return EntityModel.of(meal,
                linkTo(methodOn(MealController.class).one(meal.getId())).withSelfRel(),
                linkTo(methodOn(MealController.class).all(meal.getId(), meal.getMealType())).withRel("meals"));
    }
}
