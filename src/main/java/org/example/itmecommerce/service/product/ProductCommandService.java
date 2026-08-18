package org.example.itmecommerce.service.product;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.itmecommerce.domain.entity.Product;
import org.example.itmecommerce.dto.CreateProductRequest;
import org.example.itmecommerce.dto.ProductResponse;
import org.example.itmecommerce.mapper.ProductMapper;
import org.example.itmecommerce.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис для управления товарами.
 * -- создание новых товаров через фаьричный метод
 * -- обновление информации о товарах
 * -- удаление товара
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductCommandService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    /**
     * Создание нового товара
     * Данные поступают через Dto, валидиируем на уровне контроллера
     * Сохраняем в БД
     * Возращаем DTO
     */
    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {

        log.info("Созлаем новый товар: {} (количество: {}, цена: {})",
                request.name(), request.availableQuantity(), request.price());

        //Создаем товр через фабричный метод
        Product product = Product.createProduct(
                request.name(),
                request.availableQuantity(),
                request.price()
        );

        //Сохраняем в БД
        productRepository.save(product);
        log.info("Товар <{}> успешно создан.", request.name());

        return productMapper.toProductResponse(product);

    }

    /**
     * Обновление информации о товаре
     */
    public ProductResponse updateProduct(Long productId, CreateProductRequest request) {
        throw new UnsupportedOperationException("Пока не создали данный метод (Update Product).");
    }

    /**
     * Удаоение товара
     */
    public void deleteProduct(Long productId) {
        throw new UnsupportedOperationException("Данный метод еще не реализован (Delete Product)");
    }

}
