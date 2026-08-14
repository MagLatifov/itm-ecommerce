package org.example.itmecommerce.service.product;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.itmecommerce.domain.entity.Product;
import org.example.itmecommerce.dto.ProductResponse;
import org.example.itmecommerce.exception.NotFoundException;
import org.example.itmecommerce.mapper.ProductMapper;
import org.example.itmecommerce.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис, злесь содержатся методя для мониоринга и аналити
 * -- получить информацмю о заказе
 * -- получить все заказы с определенным статусом
 * и т.д.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductQueryService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    //Получим информацию о товаре
    @Transactional(readOnly = true)
    public ProductResponse getInfoProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Товар не найден"));
        return productMapper.toProductResponse(product);
    }

    //Получаем все продукты, но лучше делать с помошью пагинации,
    // пока сделаем просто
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        List<Product> products = productRepository.findAll();
        return productMapper.toProductResponseList(products);
    }

    //Получим товары с нулевым остатком , которых нету
    @Transactional(readOnly = true)
    public List<ProductResponse> getOutOfStockProducts() {
        List<Product> products = productRepository.findOutOfStockProducts();
        return productMapper.toProductResponseList(products);
    }

    //Получим общее количестов товаров на складе
    @Transactional(readOnly = true)
    public Long getTotalAvailableQuantity() {
        Long total = productRepository.getTotalAvailableQuantity();
        return total != null ? total : 0L;
    }

    //Получим общее количество зарезервированных товаров
    @Transactional(readOnly = true)
    public Long getTotalReservedQuantity() {
        Long total = productRepository.getTotalReservedQuantity();
        return total != null ? total : 0L;
    }

}
