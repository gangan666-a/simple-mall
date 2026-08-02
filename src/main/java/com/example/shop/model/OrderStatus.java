package com.example.shop.model;

/**
 * 订单状态：待支付 / 已支付 / 已取消
 */
public enum OrderStatus {

    CREATED("待支付"),
    PAID("已支付"),
    CANCELLED("已取消");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
