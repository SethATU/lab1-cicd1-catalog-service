package ie.atu.cicd1.catalog.service;

import ie.atu.cicd1.catalog.dto.CreateProductRequest;
import ie.atu.cicd1.catalog.model.Category;
import ie.atu.cicd1.catalog.model.Product;
import ie.atu.cicd1.catalog.repository.CatagoryRepo;
import ie.atu.cicd1.catalog.repository.ProductRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepo productRepo;

    @Mock
    private CatagoryRepo categoryRepo;

    @InjectMocks
    private ProductService productService;

    @Test
    void returnsProductsAboveMinimumPrice() {
        BigDecimal price = new BigDecimal("100");
        Product laptop = new Product();
        laptop.setName("Laptop");
        laptop.setPrice(new BigDecimal("799.99"));
        when(productRepo.findByMinimumPrice(price)).thenReturn(List.of(laptop));

        List<Product> result = productService.getByMinimumPrice(price);

        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getName());
        verify(productRepo).findByMinimumPrice(price);
    }

    @Test
    void returnsEmptyListWhenNoProductsQualify() {
        BigDecimal price = new BigDecimal("5000");
        when(productRepo.findByMinimumPrice(price)).thenReturn(List.of());

        List<Product> result = productService.getByMinimumPrice(price);

        assertTrue(result.isEmpty());
        verify(productRepo).findByMinimumPrice(price);
    }

    @Test
    void createsProductWithExistingCategory() {
        Category category = new Category(2L, "Accessories");
        CreateProductRequest request = new CreateProductRequest(
                "Keyboard", new BigDecimal("79.99"), 2L);
        when(categoryRepo.findById(2L)).thenReturn(Optional.of(category));
        when(productRepo.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.create(request);

        assertEquals("Keyboard", result.getName());
        assertEquals(new BigDecimal("79.99"), result.getPrice());
        assertSame(category, result.getCategory());
        verify(categoryRepo).findById(2L);
        verify(productRepo).save(result);
    }

    @Test
    void rejectsUnknownCategory() {
        CreateProductRequest request = new CreateProductRequest(
                "Keyboard", new BigDecimal("79.99"), 999999L);
        when(categoryRepo.findById(999999L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.create(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(categoryRepo).findById(999999L);
        verify(productRepo, never()).save(any(Product.class));
    }
}
