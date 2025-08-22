package pe.seek.owaspsecurity.service;

import pe.seek.owaspsecurity.dto.ProductRequest;
import pe.seek.owaspsecurity.dto.ProductResponse;

import java.util.List;

public interface ProductService {
    ProductResponse create(ProductRequest request);
    ProductResponse getById(Long id);
    List<ProductResponse> list();
    ProductResponse update(Long id, ProductRequest request);
    void delete(Long id);
}

