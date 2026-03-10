package com.menu.vo;

import java.util.List;

public class StatsVO {
    private Integer totalOrders;
    private Integer completedOrders;
    private Integer totalDishes;
    private List<DishRankVO> topDishes;
    
    public Integer getTotalOrders() { return totalOrders; }
    public void setTotalOrders(Integer totalOrders) { this.totalOrders = totalOrders; }
    public Integer getCompletedOrders() { return completedOrders; }
    public void setCompletedOrders(Integer completedOrders) { this.completedOrders = completedOrders; }
    public Integer getTotalDishes() { return totalDishes; }
    public void setTotalDishes(Integer totalDishes) { this.totalDishes = totalDishes; }
    public List<DishRankVO> getTopDishes() { return topDishes; }
    public void setTopDishes(List<DishRankVO> topDishes) { this.topDishes = topDishes; }

    public static class DishRankVO {
        private Long dishId;
        private String dishName;
        private Integer orderCount;
        
        public Long getDishId() { return dishId; }
        public void setDishId(Long dishId) { this.dishId = dishId; }
        public String getDishName() { return dishName; }
        public void setDishName(String dishName) { this.dishName = dishName; }
        public Integer getOrderCount() { return orderCount; }
        public void setOrderCount(Integer orderCount) { this.orderCount = orderCount; }
    }
}
