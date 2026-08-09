package org.example.itmecommerce.mapper;

//Для преобразования из Entity Product в Dto ProductResponse

import org.example.itmecommerce.domain.entity.Product;
import org.example.itmecommerce.dto.ProductResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProductMapper {

    ProductResponse toProductResponse(Product product);

    List<ProductResponse> toProductResponseList(List<Product> products);

}
