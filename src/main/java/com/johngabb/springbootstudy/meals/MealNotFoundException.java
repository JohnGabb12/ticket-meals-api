package com.johngabb.springbootstudy.meals;

public class MealNotFoundException extends RuntimeException {
    MealNotFoundException(Long id) {
        super("Could not find Meal " + String.valueOf(id));
    }
}
