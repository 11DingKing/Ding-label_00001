package com.menu.dto;

import jakarta.validation.constraints.NotBlank;

public class WishlistDTO {
    private Long id;
    @NotBlank(message = "菜名不能为空")
    private String dishName;
    private String description;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDishName() {
        return dishName;
    }

    public void setDishName(String dishName) {
        this.dishName = dishName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
