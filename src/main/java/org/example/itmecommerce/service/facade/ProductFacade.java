package org.example.itmecommerce.service.facade;

import lombok.RequiredArgsConstructor;
import org.example.itmecommerce.domain.entity.Product;
import org.example.itmecommerce.dto.CreateProductRequest;
import org.example.itmecommerce.dto.ProductResponse;
import org.example.itmecommerce.service.product.ProductCommandService;
import org.example.itmecommerce.service.product.ProductQueryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductFacade {

    private final ProductCommandService productCommandService;
    private final ProductQueryService productQueryService;

    //Методы которые производят какие то изменения в БД
    public ProductResponse createProduct(CreateProductRequest createProductRequest) {
        return productCommandService.createProduct(createProductRequest);
    }

    // Обычнве методы которые просто обращаются к БД
    public ProductResponse getProduct(Long productId) {
        return productQueryService.getInfoProduct(productId);
    }

    public List<ProductResponse> getAllProducts() {
        return productQueryService.getAllProducts();
    }

    //Товаров которых нету
    public List<ProductResponse> getOutOfStockProducts() {
        return productQueryService.getOutOfStockProducts();
    }

    //Количетво товаров на складе
    public Long getTotalAvailableQuantity() {
        return productQueryService.getTotalAvailableQuantity();
    }

    //Количетво зарезервированных
    public Long getTotalReservedQuantity() {
        return productQueryService.getTotalReservedQuantity();
    }

}
