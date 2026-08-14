package org.example.itmecommerce.domain;

public enum OrderStatus {
    NEW, // Новый заказ
    RESERVED, // Зарезервировано или Забранировано
    PAID, // Оплачено
    CANCELLED, // Отменено
    EXPIRED // Срок действия истечен
}
