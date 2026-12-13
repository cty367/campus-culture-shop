package com.cty.campusshop.entity;

public enum LogAction {
    REGISTER("注册"),
    LOGIN("登录"),
    BROWSE("浏览商品"),
    ADD_CART("加入购物车"),
    CREATE_ORDER("提交订单"),
    PAY("模拟支付"),
    SHIP("商家发货"),
    CONFIRM("确认收货"),
    CANCEL("取消订单");

    private final String label;

    LogAction(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
