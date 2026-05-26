package com.example.warehouse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.example.warehouse.ProductService.Product;
import com.example.warehouse.ProductService.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    void updateStock_shouldAddQuantity_whenProductExists() {
        Product product = new Product("P001", 10);
        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        int newStock = productService.updateStock("P001", 5);

        assertThat(newStock).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);
        verify(productRepository).findById("P001");
        verify(productRepository).save(product);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void updateStock_shouldSubtractQuantity_whenProductExistsAndStockIsEnough() {
        Product product = new Product("P001", 10);
        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        int newStock = productService.updateStock("P001", -4);

        assertThat(newStock).isEqualTo(6);
        assertThat(product.getStockQuantity()).isEqualTo(6);
        verify(productRepository).findById("P001");
        verify(productRepository).save(product);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void updateStock_shouldThrowException_whenSubtractingMoreThanCurrentStock() {
        Product product = new Product("P001", 10);
        when(productRepository.findById("P001")).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.updateStock("P001", -11))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Resulting stock would be negative");

        assertThat(product.getStockQuantity()).isEqualTo(10);
        verify(productRepository).findById("P001");
        verify(productRepository, never()).save(product);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void updateStock_shouldThrowException_whenProductDoesNotExist() {
        when(productRepository.findById("P999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock("P999", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found with ID: P999");

        verify(productRepository).findById("P999");
        verify(productRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void updateStock_shouldSaveProductWithUpdatedStock_afterValidUpdate() {
        Product product = new Product("P001", 20);
        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        int newStock = productService.updateStock("P001", -8);

        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(productCaptor.capture());
        assertThat(newStock).isEqualTo(12);
        assertThat(productCaptor.getValue().getId()).isEqualTo("P001");
        assertThat(productCaptor.getValue().getStockQuantity()).isEqualTo(12);
        verify(productRepository).findById("P001");
        verifyNoMoreInteractions(productRepository);
    }
}
