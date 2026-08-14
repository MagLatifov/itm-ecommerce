package org.example.itmecommerce.mapper;

import org.example.itmecommerce.domain.entity.Order;
import org.example.itmecommerce.dto.OrderResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {

    //Преобразум Entity Order в DTO OrderResponse
    OrderResponse toResponse(Order order);

    //Преобразуем список Entity в список DTO Orders
    List<OrderResponse> toResponseList(List<Order> orders);

}
