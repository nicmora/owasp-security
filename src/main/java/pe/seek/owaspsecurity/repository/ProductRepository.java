package pe.seek.owaspsecurity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.seek.owaspsecurity.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}

