package pe.seek.owaspsecurity.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.seek.owaspsecurity.dto.ProductRequest;
import pe.seek.owaspsecurity.dto.ProductResponse;
import pe.seek.owaspsecurity.model.Product;
import pe.seek.owaspsecurity.repository.ProductRepository;
import pe.seek.owaspsecurity.exception.NotFoundException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    ProductRepository productRepository;

    @InjectMocks
    ProductServiceImpl service;

    ProductRequest request;
    Product existing;

    @BeforeEach
    void setup() {
        request = new ProductRequest("Teclado", "Mecánico", new BigDecimal("199.99"));
        existing = Product.builder()
                .id(1L)
                .name("Mouse")
                .description("Inalámbrico")
                .price(new BigDecimal("99.99"))
                .createdAt(Instant.parse("2024-01-01T00:00:00Z"))
                .build();
    }

    @Test
    @DisplayName("create: guarda y mapea a ProductResponse")
    void create_shouldSaveAndReturnResponse() {
        Product saved = Product.builder()
                .id(10L)
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .createdAt(Instant.parse("2024-02-02T00:00:00Z"))
                .build();
        when(productRepository.save(any(Product.class))).thenReturn(saved);

        ProductResponse resp = service.create(request);

        assertNotNull(resp);
        assertEquals(10L, resp.id());
        assertEquals("Teclado", resp.name());
        assertEquals("Mecánico", resp.description());
        assertEquals(new BigDecimal("199.99"), resp.price());
        assertEquals(Instant.parse("2024-02-02T00:00:00Z"), resp.createdAt());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("getById: retorna mapeo correcto si existe")
    void getById_found() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));

        ProductResponse resp = service.getById(1L);

        assertEquals(1L, resp.id());
        assertEquals("Mouse", resp.name());
        assertEquals(new BigDecimal("99.99"), resp.price());
        assertEquals(Instant.parse("2024-01-01T00:00:00Z"), resp.createdAt());
        verify(productRepository).findById(1L);
    }

    @Test
    @DisplayName("getById: lanza NotFound si no existe")
    void getById_notFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.getById(99L));
        verify(productRepository).findById(99L);
    }

    @Test
    @DisplayName("list: mapea todos los productos")
    void list_shouldMapAll() {
        Product p2 = Product.builder()
                .id(2L)
                .name("Monitor")
                .description("27 pulgadas")
                .price(new BigDecimal("899.00"))
                .createdAt(Instant.parse("2024-03-03T00:00:00Z"))
                .build();
        when(productRepository.findAll()).thenReturn(List.of(existing, p2));

        List<ProductResponse> list = service.list();

        assertEquals(2, list.size());
        assertEquals(1L, list.get(0).id());
        assertEquals(2L, list.get(1).id());
        verify(productRepository).findAll();
    }

    @Test
    @DisplayName("update: actualiza campos y retorna respuesta")
    void update_found() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        Product updated = Product.builder()
                .id(1L)
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .createdAt(existing.getCreatedAt())
                .build();
        when(productRepository.save(any(Product.class))).thenReturn(updated);

        ProductResponse resp = service.update(1L, request);

        assertEquals(1L, resp.id());
        assertEquals("Teclado", resp.name());
        assertEquals(new BigDecimal("199.99"), resp.price());
        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("update: NotFound si no existe")
    void update_notFound() {
        when(productRepository.findById(123L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.update(123L, request));
        verify(productRepository).findById(123L);
        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("delete: elimina cuando existe")
    void delete_found() {
        when(productRepository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(productRepository).existsById(1L);
        verify(productRepository).deleteById(eq(1L));
    }

    @Test
    @DisplayName("delete: NotFound cuando no existe")
    void delete_notFound() {
        when(productRepository.existsById(999L)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> service.delete(999L));
        verify(productRepository).existsById(999L);
        verify(productRepository, never()).deleteById(any());
    }
}
